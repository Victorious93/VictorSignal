package com.victorious.victorsignal;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
/** No caller-supplied executable, shell text or arguments. */
final class WifiCommands {
    private static final String ID="/system/bin/id -u";
    private static final String HELP="/system/bin/cmd wifi help";
    private static final String SCAN="/system/bin/cmd wifi start-scan";
    private static final String RECOVER="/system/bin/cmd wifi trigger-recovery";
    private static final class Result {
        final int code;final String output;
        Result(int code,String output){this.code=code;this.output=output;}
        boolean ok(){return code==0;}
        String message(){return "Exit "+code+(output.isEmpty()?"":" · "+output);}
    }
    private static Result run(boolean su,String fixed){
        Process proc=null;
        try{
            proc=new ProcessBuilder(su?new String[]{"su","-c",fixed}:new String[]{"/system/bin/sh","-c",fixed}).redirectErrorStream(true).start();
            final Process running=proc;final ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            Thread drain=new Thread(()->{try(InputStream in=running.getInputStream()){byte[] buf=new byte[1024];int n;while((n=in.read(buf))!=-1){synchronized(bytes){int allowed=Math.min(n,Math.max(0,65536-bytes.size()));bytes.write(buf,0,allowed);}}}catch(IOException ignored){}},"wifi-command-output");
            drain.setDaemon(true);drain.start();
            if(!proc.waitFor(20,TimeUnit.SECONDS)){proc.destroyForcibly();return new Result(-1,"Command timed out; action outcome unknown. Check Android network state.");}
            drain.join(1000);synchronized(bytes){return new Result(proc.exitValue(),new String(bytes.toByteArray(),StandardCharsets.UTF_8).trim());}
        }catch(InterruptedException e){Thread.currentThread().interrupt();return new Result(-1,"Interrupted; outcome unknown");}
        catch(Exception e){return new Result(-1,e.getClass().getSimpleName());}
        finally{if(proc!=null)proc.destroy();}
    }
    static String cellDiagnosticCapability(){
        Result id=run(true,ID);
        if(!id.ok()||!"0".equals(id.output))return "Root UID not verified.";
        Result probe=run(true,"if [ -e /dev/diag ]; then if [ -r /dev/diag ]; then echo present-readable; else echo present-unreadable; fi; else echo absent; fi");
        return "Root UID verified.\nDiagnostic device: "+probe.message()+"\nRead-only existence/permission probe; no capture. Modem and SELinux compatibility remain unverified.";
    }
    static String capability(boolean su){
        Result id=run(su,ID);if(!id.ok())return "Privilege unavailable: "+id.message();
        Result help=run(su,HELP);boolean scan=help.ok()&&hasCommand(help.output,"start-scan"),recover="0".equals(id.output)&&help.ok()&&hasCommand(help.output,"trigger-recovery");
        return "UID: "+id.output+"\nWi-Fi scan: "+(scan?"Advertised by OS":"Not advertised")+"\nWi-Fi restart: "+(recover?"Advertised for root":"Not available for this identity/OS")+"\nDevice execution still needs verification.";
    }
    private static boolean hasCommand(String help,String command){
        for(String line:help.split("\\r?\\n")){String s=line.trim();if(s.equals(command)||s.startsWith(command+" "))return true;}return false;
    }
    static String execute(boolean su,boolean recover){
        Result id=run(su,ID);if(!id.ok())return "Privilege unavailable: "+id.message();
        if((su||recover)&&!"0".equals(id.output))return "Root UID required.";
        if(!"0".equals(id.output)&&!"2000".equals(id.output))return "Unsupported UID.";
        Result help=run(su,HELP);String command=recover?"trigger-recovery":"start-scan";
        if(!help.ok()||!hasCommand(help.output,command))return "Command not advertised by this Android build.";
        Result result=run(su,recover?RECOVER:SCAN);
        return result.ok()?"Request accepted by command (not verified recovery). Check network state.":result.message();
    }
}

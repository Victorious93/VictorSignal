package com.victorious.victorsignal;
interface IWifiOperations {
    String capability() = 1;
    String scan() = 2;
    String recover() = 3;
    void destroy() = 16777114;
}

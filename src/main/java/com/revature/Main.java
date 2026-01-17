package com.revature;

import com.revature.util.JavalinUtil;
import io.javalin.Javalin;

public class Main {
    public static void main(String[] args) {
        Javalin server = JavalinUtil.startServer();
    }
}

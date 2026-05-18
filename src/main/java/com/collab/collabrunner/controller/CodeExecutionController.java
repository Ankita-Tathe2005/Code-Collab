package com.collab.collabrunner.controller;

import org.springframework.web.bind.annotation.*;

import java.io.*;
import java.util.Map;

@RestController
@RequestMapping("/api/code")
public class CodeExecutionController {

@PostMapping("/run")
public String runCode(@RequestBody Map<String, String> request) {

    String code = request.get("code");
    String language = request.get("language");

    try {

        if ("java".equals(language)) {
            return runJava(code);
        } 
        else if ("python".equals(language)) {
            return runPython(code);
        } 
        else if ("javascript".equals(language)) {
            return runJS(code);
        } 
        else {
            return "❌ Unsupported language";
        }

    } catch (Exception e) {
        return "❌ Error: " + e.getMessage();
    }
}

private String runJava(String code) throws Exception {
    FileWriter writer = new FileWriter("Temp.java");
    writer.write(code);
    writer.close();

    new File("Temp.class").delete();

    Process compile = Runtime.getRuntime().exec("javac Temp.java");
    compile.waitFor();

    BufferedReader err = new BufferedReader(
        new InputStreamReader(compile.getErrorStream())
    );

    StringBuilder error = new StringBuilder();
    String line;

    while ((line = err.readLine()) != null) {
        error.append(line).append("\n");
    }

    if (error.length() > 0) return "❌ Compile Error:\n" + error;

    Process run = Runtime.getRuntime().exec("java Temp");

    BufferedReader output = new BufferedReader(
        new InputStreamReader(run.getInputStream())
    );

    StringBuilder result = new StringBuilder();
    while ((line = output.readLine()) != null) {
        result.append(line).append("\n");
    }

    return result.toString();
}

private String runPython(String code) throws Exception {
    FileWriter writer = new FileWriter("temp.py");
    writer.write(code);
    writer.close();

    Process run = Runtime.getRuntime().exec("python temp.py");

    BufferedReader output = new BufferedReader(
        new InputStreamReader(run.getInputStream())
    );

    BufferedReader err = new BufferedReader(
        new InputStreamReader(run.getErrorStream())
    );

    StringBuilder result = new StringBuilder();
    String line;

    while ((line = output.readLine()) != null) {
        result.append(line).append("\n");
    }

    while ((line = err.readLine()) != null) {
        result.append(line).append("\n");
    }

    return result.toString();
}

private String runJS(String code) throws Exception {
    FileWriter writer = new FileWriter("temp.js");
    writer.write(code);
    writer.close();

    Process run = Runtime.getRuntime().exec("node temp.js");

    BufferedReader output = new BufferedReader(
        new InputStreamReader(run.getInputStream())
    );

    BufferedReader err = new BufferedReader(
        new InputStreamReader(run.getErrorStream())
    );

    StringBuilder result = new StringBuilder();
    String line;

    while ((line = output.readLine()) != null) {
        result.append(line).append("\n");
    }

    while ((line = err.readLine()) != null) {
        result.append(line).append("\n");
    }

    return result.toString();
}

}

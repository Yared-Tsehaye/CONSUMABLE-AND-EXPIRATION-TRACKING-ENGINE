#!/bin/bash
javac -d out $(find src -name "*.java") && java -cp out com.expiryengine.app.Main

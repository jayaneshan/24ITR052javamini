#!/bin/bash
echo "=== BLOOD DONATION SYSTEM ==="
echo "Compiling..."
javac -cp "lib/mysql-connector-j-9.5.0.jar:." src/*.java

if [ $? -eq 0 ]; then
    echo "Running..."
    java -cp "lib/mysql-connector-j-9.5.0.jar:.:src" LoginFrame
else
    echo "COMPILE FAILED!"
fi

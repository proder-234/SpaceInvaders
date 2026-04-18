# Space Invaders 2026

## Building
find src -name "*.java" > sources.txt
javac -d bin @sources.txt

## Running
java -cp "bin:src" spaceinvaders.Main

# CMPE250 – Freelancer Matching System

This project is a command-driven simulation of a freelancer–customer service platform.
The program processes textual commands from an input file and produces corresponding outputs in an output file.

All logic is implemented in Java and designed to be compiled and executed via terminal.

Project Structure
-----------------
src/
  Main.java
  GigMatchPro.java
  Freelancer.java
  Customer.java
  User.java
  (other supporting classes)

test/
  Type1/
    inputs/
    outputs/
  Type2/
    inputs/
    outputs/
  Type3/
    inputs/
    outputs/

Compilation
-----------
From the project root directory:

javac src/*.java

Execution
---------
The program must be executed with exactly two arguments:
1. Input file path
2. Output file path

General usage:

java -cp src Main <input_file> <output_file>

Example Run
-----------
java -cp src Main test/Type1/inputs/t1_small_1a.txt output.txt

View output:
cat output.txt

Manual Input Example
--------------------
Create a custom input file:

register_customer c1
register_freelancer f1 paint 100 50 50 50 50 50
request_job c1 paint 3
complete_and_rate f1 5

Run:
java -cp src Main my_input.txt my_output.txt

Notes
-----
- The main entry point is Main.java.
- Commands are processed line by line.
- Each command produces exactly one output line.
- Compatible with the assignment-required commands:

javac *.java
java Main <input_file> <output_file>

(adapted for the src/ directory structure)

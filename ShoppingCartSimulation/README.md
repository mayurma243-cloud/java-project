# JavaMart – E-Commerce Shopping Cart Simulation (Pure Java)

## Run in VS Code
1. Install the **Java** extension by Oracle (`oracle.oracle-java`).
   Do not install Microsoft's Java extensions alongside it; the two conflict.
2. File → Open Folder… → select `ShoppingCartSimulation` (this folder, not a parent folder).
3. Open `src/com/javamart/Main.java`, set breakpoints, and press **F5**
   ("Run JavaMart Shopping Cart" in `.vscode/launch.json` uses the `jdk` debugger).

## Run from a terminal
```bash
javac -d bin $(find src -name "*.java")
java -cp bin com.javamart.Main
```
Requires JDK 11+.

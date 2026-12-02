# How to combine the three member ZIPs

The three ZIPs are designed to merge into the **same folder**.

## Easiest method

1. Create an empty folder on Desktop named `HappyVibeCoding`.
2. Open `Member1-Architecture-Security.zip` and copy its `HappyVibeCoding` contents into your Desktop `HappyVibeCoding` folder.
3. Do the same with Member 2.
4. Do the same with Member 3.
5. Windows may ask to merge folders such as `src`. Choose **Yes/Merge**.
6. It should NOT ask to replace Java files, because every Java file has only one owner.
7. Open the final `HappyVibeCoding` folder in IntelliJ.
8. Confirm `pom.xml` is directly inside the folder.
9. Set JDK 21.
10. Reload Maven.
11. Run Maven `javafx:run`.

The merged result is the complete project.

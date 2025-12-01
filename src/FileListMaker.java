import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class FileListMaker {

    private static final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        boolean needsToBeSaved = false;
        Path currentFile = null;

        boolean quit = false;
        while (!quit) {
            printMenu(currentFile, needsToBeSaved);
            String choice = prompt("Choose an option").trim().toUpperCase();

            switch (choice) {
                case "A":
                    String addVal = prompt("Enter item to ADD");
                    list.add(addVal);
                    needsToBeSaved = true;
                    System.out.println("Added.");
                    break;

                case "D":
                    if (list.isEmpty()) {
                        System.out.println("List is empty.");
                        break;
                    }
                    viewList(list);
                    int delIndex = promptForIndex("Enter index to DELETE", list.size());
                    String removed = list.remove(delIndex - 1);
                    System.out.println("Removed: " + removed);
                    needsToBeSaved = true;
                    break;

                case "I":
                    String insVal = prompt("Enter item to INSERT");
                    int insPos = promptForIndex("Enter position to insert at (1.." + (list.size() + 1) + ")", list.size() + 1);
                    list.add(insPos - 1, insVal);
                    needsToBeSaved = true;
                    System.out.println("Inserted.");
                    break;

                case "V":
                    viewList(list);
                    break;

                case "M":
                    if (list.isEmpty()) {
                        System.out.println("List is empty.");
                        break;
                    }
                    viewList(list);
                    int from = promptForIndex("Enter index of item to MOVE", list.size());
                    int to = promptForIndex("Enter destination index (1.." + list.size() + ")", list.size());
                    String item = list.remove(from - 1);
                    list.add(to - 1, item);
                    needsToBeSaved = true;
                    System.out.println("Moved.");
                    break;

                case "O":
                    if (needsToBeSaved && confirm("You have unsaved changes. Save before opening another file?")) {
                        if (!saveCurrent(list, currentFile)) {
                            System.out.println("Save failed or cancelled. Aborting open.");
                            break;
                        }
                        needsToBeSaved = false;
                    } else if (needsToBeSaved && !confirm("Discard unsaved changes and open another file?")) {
                        System.out.println("Open cancelled.");
                        break;
                    }

                    String openBase = prompt("Enter filename to OPEN (base name, .txt optional)");
                    Path openPath = FileSupport.pathForBaseName(openBase);
                    try {
                        List<String> loaded = FileSupport.loadFile(openPath);
                        list.clear();
                        list.addAll(loaded);
                        currentFile = openPath;
                        needsToBeSaved = false;
                        System.out.println("Loaded " + openPath + " (" + list.size() + " lines)");
                    } catch (IOException e) {
                        System.out.println("Error loading file: " + e.getMessage());
                    }
                    break;

                case "S":
                    if (currentFile == null) {
                        String saveBase = prompt("Enter base filename to SAVE AS (no extension)");
                        currentFile = FileSupport.pathForBaseName(saveBase);
                    }
                    try {
                        FileSupport.saveFile(currentFile, list);
                        needsToBeSaved = false;
                        System.out.println("Saved to " + currentFile);
                    } catch (IOException e) {
                        System.out.println("Error saving file: " + e.getMessage());
                    }
                    break;

                case "C":
                    if (list.isEmpty()) {
                        System.out.println("List already empty.");
                        break;
                    }
                    if (confirm("Are you sure you want to CLEAR the list?")) {
                        list.clear();
                        needsToBeSaved = true;
                        currentFile = null;
                        System.out.println("Cleared.");
                    } else {
                        System.out.println("Clear cancelled.");
                    }
                    break;

                case "Q":
                    if (needsToBeSaved) {
                        System.out.println("You have unsaved changes.");
                        if (confirm("Save before quitting?")) {
                            if (!saveCurrent(list, currentFile)) {
                                System.out.println("Quit cancelled (save failed).");
                                break;
                            }
                        } else if (!confirm("Discard changes and quit?")) {
                            System.out.println("Quit cancelled.");
                            break;
                        }
                    }
                    quit = true;
                    System.out.println("Goodbye.");
                    break;

                default:
                    System.out.println("Unknown option.");
            }
            System.out.println();
        }
    }

    private static boolean saveCurrent(List<String> list, Path currentFile) {
        if (currentFile == null) {
            String saveBase = prompt("Enter base filename to SAVE AS (no extension)");
            currentFile = FileSupport.pathForBaseName(saveBase);
        }
        try {
            FileSupport.saveFile(currentFile, list);
            System.out.println("Saved to " + currentFile);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
            return false;
        }
    }

    private static void printMenu(Path currentFile, boolean needsToBeSaved) {
        System.out.println("====== File List Maker ======");
        System.out.println("(A) Add   (D) Delete   (I) Insert   (V) View");
        System.out.println("(M) Move  (O) Open     (S) Save     (C) Clear");
        System.out.println("(Q) Quit");
        System.out.println("Current file: " + (currentFile == null ? "<unsaved list>" : currentFile.getFileName()));
        System.out.println("Unsaved changes: " + (needsToBeSaved ? "YES" : "NO"));
    }

    private static void viewList(List<String> list) {
        System.out.println("----- Current List -----");
        if (list.isEmpty()) {
            System.out.println("[empty]");
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            System.out.printf("%3d: %s%n", i + 1, list.get(i));
        }
    }

    private static String prompt(String prompt) {
        System.out.print(prompt + ": ");
        return in.nextLine();
    }

    private static boolean confirm(String prompt) {
        while (true) {
            String r = prompt(prompt + " (Y/N)").trim().toUpperCase();
            if (r.equals("Y") || r.equals("YES")) return true;
            if (r.equals("N") || r.equals("NO")) return false;
            System.out.println("Enter Y or N.");
        }
    }

    private static int promptForIndex(String prompt, int maxInclusive) {
        while (true) {
            String r = prompt(prompt + " (1.." + maxInclusive + ")");
            try {
                int v = Integer.parseInt(r);
                if (v >= 1 && v <= maxInclusive) return v;
            } catch (NumberFormatException ignored) {}
            System.out.println("Enter a valid integer between 1 and " + maxInclusive + ".");
        }
    }
}
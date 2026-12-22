import java.io.*;    // file read/write
import java.util.*;  // Scanner, Map, LinkedHashMap

// INTERFACE: kandippa irukka vendiya actions
interface Issuable {
    void issue() throws LibraryException;
    void giveBack() throws LibraryException;
}

// CUSTOM EXCEPTION: namma sondha error type
class LibraryException extends Exception {
    LibraryException(String message) { super(message); }
}

// ABSTRACTION: idhula irundhu direct-a object create panna mudiyaadhu
abstract class LibraryItem implements Issuable {
    private final int id;          // ENCAPSULATION: private data
    private final String title;
    private boolean issued;

    LibraryItem(int id, String title, boolean issued) {   // CONSTRUCTOR
        this.id = id;
        this.title = title;
        this.issued = issued;
    }

    int getId() { return id; }
    abstract String getType();     // child class idha ezhudhanum

    public void issue() throws LibraryException {
        if (issued) throw new LibraryException("Already issued.");
        issued = true;
    }

    public void giveBack() throws LibraryException {
        if (!issued) throw new LibraryException("It was not issued.");
        issued = false;
    }

    String toFileLine() { return getType() + "|" + issued + "|" + id + "|" + title; }

    @Override
    public String toString() {
        return id + " | " + getType() + " | " + title + " | " + (issued ? "Issued" : "Available");
    }
}

// INHERITANCE: parent-oda features child-ku varum
class Book extends LibraryItem {
    Book(int id, String title, boolean issued) { super(id, title, issued); }
    @Override String getType() { return "Book"; }       // POLYMORPHISM
}

class Magazine extends LibraryItem {
    Magazine(int id, String title, boolean issued) { super(id, title, issued); }
    @Override String getType() { return "Magazine"; }   // same method, vera result
}

class Library {
    private final Map<Integer, LibraryItem> items = new LinkedHashMap<>();  // COLLECTION
    private final File file = new File("library.txt");

    void add(String type, String title) throws IOException {
        int id = items.size() + 1;    // delete option illa, so idhu safe
        items.put(id, type.equals("2") ? new Magazine(id, title, false) : new Book(id, title, false));
        save();
        System.out.println("Added with ID " + id);
    }

    void showAll() {
        if (items.isEmpty()) System.out.println("Library is empty.");
        for (LibraryItem item : items.values()) System.out.println(item);
    }

    void changeStatus(int id, boolean issue) throws LibraryException, IOException {
        LibraryItem item = items.get(id);       // ID vechu thedum
        if (item == null) throw new LibraryException("Item not found.");
        if (issue) item.issue(); else item.giveBack();
        save();
        System.out.println("Done.");
    }

    private void save() throws IOException {    // FILE HANDLING: write
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            for (LibraryItem item : items.values()) out.println(item.toFileLine());
        }
    }

    void load() throws IOException {            // FILE HANDLING: read
        if (!file.exists()) return;
        try (Scanner in = new Scanner(file, "UTF-8")) {
            while (in.hasNextLine()) {
                String[] p = in.nextLine().split("\\|", 4);
                int id = Integer.parseInt(p[2]);
                boolean issued = Boolean.parseBoolean(p[1]);
                items.put(id, p[0].equals("Magazine") ? new Magazine(id, p[3], issued) : new Book(id, p[3], issued));
            }
        }
    }
}

public class LibraryManagement {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        Library library = new Library();
        library.load();                          // pazhaya data-va edukkum

        while (true) {                           // LOOP
            System.out.println("\n1.Add  2.Show  3.Issue  4.Return  5.Exit");
            String choice = sc.nextLine().trim();
            if (choice.equals("5")) break;
            try {                                // EXCEPTION HANDLING
                switch (choice) {
                    case "1":
                        System.out.println("Type: 1.Book  2.Magazine");
                        String type = sc.nextLine().trim();
                        System.out.println("Title:");
                        library.add(type, sc.nextLine());
                        break;
                    case "2":
                        library.showAll();
                        break;
                    case "3":
                    case "4":
                        System.out.println("ID:");
                        library.changeStatus(Integer.parseInt(sc.nextLine().trim()), choice.equals("3"));
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please type a number.");
            } catch (LibraryException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}

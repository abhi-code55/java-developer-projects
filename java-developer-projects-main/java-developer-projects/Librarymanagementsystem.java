import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class BookException extends Exception {
    public BookException(String message) {
        super(message);
    }
}
class Book {
    private int id;
    private String title;
    private boolean available;
    private LocalDate dueDate;

    public Book(int id, String title) {
        this.id = id;
        this.title = title;
        this.available = true;
        this.dueDate = null;
    }
    public int getId() {
        return id;
    }
    public String getTitle() {
        return title;
    }
    public boolean isAvailable() {
        return available;
    }
    public LocalDate getDueDate() {
        return dueDate;
    }
    public void borrowBook() throws BookException {
        if (!available) {
            throw new BookException("Book is already borrowed.");
        }
        available = false;
        dueDate = LocalDate.now().plusDays(14);
    }
    public void returnBook() throws BookException {
        if (available) {
            throw new BookException("Book is already available in the library.");
        }
        available = true;
        dueDate = null;
    }
    public void displayBook() {
        System.out.println("Book ID: " + id);
        System.out.println("Title: " + title);
        if (available) {
            System.out.println("Status: Available");
        } else {
            System.out.println("Status: Borrowed");
            System.out.println("Due Date: " + dueDate);
            if (LocalDate.now().isAfter(dueDate)) {
                System.out.println("Note: This book is overdue!");
            }
        }
        System.out.println();
    }
}

public class Librarymanagementsystem {
    private List<Book> books;
    private int nextId;
    public Librarymanagementsystem() {
        books = new ArrayList<>();
        nextId = 1;
    }
    public void addBook(String title) {
        if (title == null || title.trim().isEmpty()) {
            System.out.println("Book title cannot be empty.");
            return;
        }
        Book book = new Book(nextId, title.trim());
        books.add(book);
        nextId++;
        System.out.println(book.getTitle() + " added successfully with ID " + book.getId() + ".");
    }
    public Book findBook(int id) {
        for (Book book : books) {
            if (book.getId() == id) {
                return book;
            }
        }
        return null;
    }
    public void searchByTitle(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Please enter a keyword to search.");
            return;
        }
        boolean found = false;
        String lowerKeyword = keyword.trim().toLowerCase();
        for (Book book : books) {
            if (book.getTitle().toLowerCase().contains(lowerKeyword)) {
                book.displayBook();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No books found matching \"" + keyword + "\".");
        }
    }
    public void deleteBook(int id) {
        Book book = findBook(id);
        if (book == null) {
            System.out.println("Book ID " + id + " not found.");
            return;
        }
        if (!book.isAvailable()) {
            System.out.println("Cannot delete this book, it is currently borrowed.");
            return;
        }
        books.remove(book);
        System.out.println("Book removed: " + book.getTitle());
    }
    public void borrowBook(int id) {
        Book book = findBook(id);
        if (book == null) {
            System.out.println("Book ID " + id + " not found.");
            return;
        }
        try {
            book.borrowBook();
            System.out.println("Book borrowed successfully: " + book.getTitle());
        } catch (BookException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    public void returnBook(int id) {
        Book book = findBook(id);
        if (book == null) {
            System.out.println("Book ID " + id + " not found.");
            return;
        }
        try {
            book.returnBook();
            System.out.println("Book returned successfully: " + book.getTitle());
        } catch (BookException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    public void showBooks() {
        if (books.isEmpty()) {
            System.out.println("\nNo books in the library yet.");
            return;
        }
        System.out.println("\nLibrary Books");
        System.out.println("----------------------------");
        for (Book book : books) {
            book.displayBook();
        }
    }
    public void showBorrowedBooks() {
        System.out.println("\nBorrowed Books");
        System.out.println("----------------------------");
        boolean found = false;
        for (Book book : books) {
            if (!book.isAvailable()) {
                book.displayBook();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No books are currently borrowed.");
        }
    }
    public static void main(String[] args) {
        Librarymanagementsystem library = new Librarymanagementsystem();
        Scanner scanner = new Scanner(System.in);

        // Preloaded books (IDs 1 to 10)
        library.addBook("Java Developer");
        library.addBook("Python Developer");
        library.addBook("Data Structures");
        library.addBook("C Programming");
        library.addBook("C++ Programming");
        library.addBook("Database Management System");
        library.addBook("Web Development Basics");
        library.addBook("Operating System Concepts");
        library.addBook("Computer Networks");
        library.addBook("Software Engineering");
        boolean running = true;
        while (running) {
            System.out.println("\n===== Library Management System =====");
            System.out.println("1. Add Book");
            System.out.println("2. Borrow Book");
            System.out.println("3. Return Book");
            System.out.println("4. Show All Books");
            System.out.println("5. Search Book by Title");
            System.out.println("6. Delete Book");
            System.out.println("7. Show Borrowed Books");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }
            switch (choice) {
                case 1:
                    System.out.print("Enter book title: ");
                    String title = scanner.nextLine();
                    library.addBook(title);
                    break;
                case 2:
                    System.out.print("Enter book ID to borrow: ");
                    int borrowId = readInt(scanner);
                    if (borrowId == -1) {
                        System.out.println("Please enter a valid book ID.");
                    } else {
                        library.borrowBook(borrowId);
                    }
                    break;
                case 3:
                    System.out.print("Enter book ID to return: ");
                    int returnId = readInt(scanner);
                    if (returnId == -1) {
                        System.out.println("Please enter a valid book ID.");
                    } else {
                        library.returnBook(returnId);
                    }
                    break;
                case 4:
                    library.showBooks();
                    break;
                case 5:
                    System.out.print("Enter title keyword: ");
                    String keyword = scanner.nextLine();
                    library.searchByTitle(keyword);
                    break;
                case 6:
                    System.out.print("Enter book ID to delete: ");
                    int deleteId = readInt(scanner);
                    if (deleteId == -1) {
                        System.out.println("Please enter a valid book ID.");
                    } else {
                        library.deleteBook(deleteId);
                    }
                    break;
                case 7:
                    library.showBorrowedBooks();
                    break;
                case 8:
                    running = false;
                    System.out.println("Exiting the library system. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice, please pick an option from 1 to 8.");
            }
        }
        scanner.close();
    }
    private static int readInt(Scanner scanner) {
        String line = scanner.nextLine();
        try {
            return Integer.parseInt(line.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
package sn.isi.biblio.ui;

import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.model.Author;
import sn.isi.biblio.model.Book;
import sn.isi.biblio.model.BookDetail;
import sn.isi.biblio.model.Category;
import sn.isi.biblio.model.Loan;
import sn.isi.biblio.model.StatRow;
import sn.isi.biblio.model.Student;
import sn.isi.biblio.service.AuthorService;
import sn.isi.biblio.service.BookService;
import sn.isi.biblio.service.CategoryService;
import sn.isi.biblio.service.LoanService;
import sn.isi.biblio.service.StatsService;
import sn.isi.biblio.service.StudentService;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainMenu {

    private final InputReader in = new InputReader();
    private final CategoryService categoryService = new CategoryService();
    private final AuthorService authorService = new AuthorService();
    private final BookService bookService = new BookService();
    private final StudentService studentService = new StudentService();
    private final LoanService loanService = new LoanService();
    private final StatsService statsService = new StatsService();

    public void run() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("===== BIBLIOTHEQUE UNIVERSITAIRE =====");
            System.out.println("1. Categories");
            System.out.println("2. Auteurs");
            System.out.println("3. Livres");
            System.out.println("4. Etudiants");
            System.out.println("5. Emprunts");
            System.out.println("6. Statistiques");
            System.out.println("0. Quitter");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> categoriesMenu();
                case 2 -> authorsMenu();
                case 3 -> booksMenu();
                case 4 -> studentsMenu();
                case 5 -> loansMenu();
                case 6 -> safe(this::showStatistics);
                case 0 -> System.out.println("Au revoir.");
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void safe(Runnable action) {
        try {
            action.run();
        } catch (BusinessRuleException e) {
            System.out.println("Refuse : " + e.getMessage());
        } catch (DaoException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------- Categories

    private void categoriesMenu() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("--- CATEGORIES ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Lister (avec le nombre de livres)");
            System.out.println("0. Retour");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> safe(this::addCategory);
                case 2 -> safe(this::editCategory);
                case 3 -> safe(this::deleteCategory);
                case 4 -> safe(this::listCategories);
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void addCategory() {
        Category c = categoryService.add(in.readString("Libelle"));
        System.out.println("Categorie ajoutee : " + c.getLabel() + " (id " + c.getId() + ")");
    }

    private void editCategory() {
        listCategories();
        int id = in.readInt("ID de la categorie");
        categoryService.rename(id, in.readString("Nouveau libelle"));
        System.out.println("Categorie modifiee.");
    }

    private void deleteCategory() {
        listCategories();
        categoryService.delete(in.readInt("ID de la categorie a supprimer"));
        System.out.println("Categorie supprimee.");
    }

    private void listCategories() {
        Map<Category, Integer> map = categoryService.listWithBookCount();
        if (map.isEmpty()) {
            System.out.println("Aucune categorie.");
            return;
        }
        map.forEach((c, n) -> System.out.println(c.getId() + ". " + c.getLabel() + " (" + n + " livre(s))"));
    }

    // ------------------------------------------------------------------- Authors

    private void authorsMenu() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("--- AUTEURS ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Lister");
            System.out.println("5. Rechercher par nom");
            System.out.println("6. Livres d'un auteur");
            System.out.println("0. Retour");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> safe(this::addAuthor);
                case 2 -> safe(this::editAuthor);
                case 3 -> safe(this::deleteAuthor);
                case 4 -> safe(this::listAuthors);
                case 5 -> safe(this::searchAuthors);
                case 6 -> safe(this::booksOfAuthor);
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void addAuthor() {
        Author a = authorService.add(in.readString("Nom"), in.readString("Prenom"),
                in.readString("Nationalite"));
        System.out.println("Auteur ajoute (id " + a.getId() + ").");
    }

    private void editAuthor() {
        listAuthors();
        int id = in.readInt("ID de l'auteur");
        authorService.update(id, in.readString("Nom"), in.readString("Prenom"),
                in.readString("Nationalite"));
        System.out.println("Auteur modifie.");
    }

    private void deleteAuthor() {
        listAuthors();
        authorService.delete(in.readInt("ID de l'auteur a supprimer"));
        System.out.println("Auteur supprime.");
    }

    private void listAuthors() {
        printAuthors(authorService.listAll());
    }

    private void searchAuthors() {
        printAuthors(authorService.search(in.readString("Nom (partiel)")));
    }

    private void printAuthors(List<Author> authors) {
        if (authors.isEmpty()) {
            System.out.println("Aucun auteur.");
            return;
        }
        for (Author a : authors) {
            String first = a.getFirstName() == null ? "" : a.getFirstName() + " ";
            System.out.println(a.getId() + ". " + first + a.getLastName()
                    + (a.getNationality() == null ? "" : " (" + a.getNationality() + ")"));
        }
    }

    private void booksOfAuthor() {
        listAuthors();
        printBooks(bookService.booksOfAuthor(in.readInt("ID de l'auteur")));
    }

    // --------------------------------------------------------------------- Books

    private void booksMenu() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("--- LIVRES ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Associer un auteur a un livre");
            System.out.println("3. Modifier");
            System.out.println("4. Supprimer");
            System.out.println("5. Rechercher (titre, ISBN, auteur, categorie)");
            System.out.println("6. Detail d'un livre");
            System.out.println("7. Lister");
            System.out.println("0. Retour");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> safe(this::addBook);
                case 2 -> safe(this::assignAuthor);
                case 3 -> safe(this::editBook);
                case 4 -> safe(this::deleteBook);
                case 5 -> safe(this::searchBooks);
                case 6 -> safe(this::bookDetail);
                case 7 -> safe(() -> printBooks(bookService.listAll()));
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void addBook() {
        listCategories();
        listAuthors();
        String isbn = in.readString("ISBN");
        String title = in.readString("Titre");
        Integer year = in.readOptionalInt("Annee de publication");
        String publisher = in.readString("Editeur");
        Integer pages = in.readOptionalInt("Nombre de pages");
        int total = in.readInt("Nombre d'exemplaires");
        int categoryId = in.readInt("ID de la categorie");
        int authorId = in.readInt("ID de l'auteur");
        Book b = bookService.add(isbn, title, year, publisher, pages, total, categoryId, authorId);
        System.out.println("Livre ajoute (id " + b.getId() + ").");
    }

    private void editBook() {
        printBooks(bookService.listAll());
        int id = in.readInt("ID du livre a modifier");
        listCategories();
        listAuthors();
        String isbn = in.readString("ISBN");
        String title = in.readString("Titre");
        Integer year = in.readOptionalInt("Annee de publication");
        String publisher = in.readString("Editeur");
        Integer pages = in.readOptionalInt("Nombre de pages");
        int total = in.readInt("Nombre d'exemplaires");
        int categoryId = in.readInt("ID de la categorie");
        int authorId = in.readInt("ID de l'auteur");
        bookService.update(id, isbn, title, year, publisher, pages, total, categoryId, authorId);
        System.out.println("Livre modifie.");
    }

    private void assignAuthor() {
        printBooks(bookService.listAll());
        int bookId = in.readInt("ID du livre");
        listAuthors();
        int authorId = in.readInt("ID de l'auteur");
        bookService.assignAuthor(bookId, authorId);
        System.out.println("Auteur associe au livre.");
    }

    private void deleteBook() {
        printBooks(bookService.listAll());
        bookService.delete(in.readInt("ID du livre a supprimer"));
        System.out.println("Livre supprime.");
    }

    private void searchBooks() {
        printBooks(bookService.search(in.readString("Mot-cle")));
    }

    private void bookDetail() {
        BookDetail d = bookService.detail(in.readInt("ID du livre"));
        Book b = d.book();
        System.out.println("Titre       : " + b.getTitle());
        System.out.println("ISBN        : " + b.getIsbn());
        System.out.println("Auteur      : " + d.authorName());
        System.out.println("Categorie   : " + d.categoryLabel());
        System.out.println("Annee       : " + (b.getPublicationYear() == null ? "-" : b.getPublicationYear()));
        System.out.println("Editeur     : " + (b.getPublisher() == null ? "-" : b.getPublisher()));
        System.out.println("Pages       : " + (b.getPageCount() == null ? "-" : b.getPageCount()));
        System.out.println("Exemplaires : " + b.getAvailableCopies() + " disponible(s) sur " + b.getTotalCopies());
    }

    private void printBooks(List<Book> books) {
        if (books.isEmpty()) {
            System.out.println("Aucun livre.");
            return;
        }
        for (Book b : books) {
            System.out.println(b.getId() + ". " + b.getTitle() + " [" + b.getIsbn() + "] - "
                    + b.getAvailableCopies() + "/" + b.getTotalCopies() + " disponible(s)");
        }
    }

    // ------------------------------------------------------------------ Students

    private void studentsMenu() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("--- ETUDIANTS ---");
            System.out.println("1. Ajouter");
            System.out.println("2. Modifier");
            System.out.println("3. Supprimer");
            System.out.println("4. Rechercher (matricule ou nom)");
            System.out.println("5. Historique des emprunts d'un etudiant");
            System.out.println("6. Lister");
            System.out.println("0. Retour");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> safe(this::addStudent);
                case 2 -> safe(this::editStudent);
                case 3 -> safe(this::deleteStudent);
                case 4 -> safe(() -> printStudents(studentService.search(in.readString("Matricule ou nom"))));
                case 5 -> safe(this::studentHistory);
                case 6 -> safe(() -> printStudents(studentService.listAll()));
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void addStudent() {
        Student s = studentService.add(in.readString("Matricule"), in.readString("Nom"),
                in.readString("Prenom"), in.readString("Email"),
                in.readString("Filiere"), in.readString("Niveau (L1, L2, L3, M1, M2)"));
        System.out.println("Etudiant ajoute (id " + s.getId() + ").");
    }

    private void editStudent() {
        printStudents(studentService.listAll());
        int id = in.readInt("ID de l'etudiant");
        studentService.update(id, in.readString("Matricule"), in.readString("Nom"),
                in.readString("Prenom"), in.readString("Email"),
                in.readString("Filiere"), in.readString("Niveau (L1, L2, L3, M1, M2)"));
        System.out.println("Etudiant modifie.");
    }

    private void deleteStudent() {
        printStudents(studentService.listAll());
        studentService.delete(in.readInt("ID de l'etudiant a supprimer"));
        System.out.println("Etudiant supprime.");
    }

    private void studentHistory() {
        int id = in.readInt("ID de l'etudiant");
        List<Loan> loans = loanService.historyOfStudent(id);
        if (loans.isEmpty()) {
            System.out.println("Aucun emprunt.");
            return;
        }
        loans.forEach(this::printLoan);
    }

    private void printStudents(List<Student> students) {
        if (students.isEmpty()) {
            System.out.println("Aucun etudiant.");
            return;
        }
        for (Student s : students) {
            System.out.println(s.getId() + ". " + s.getStudentNumber() + " - " + s.getFirstName() + " "
                    + s.getLastName() + " (" + s.getLevel() + ", " + s.getEmail() + ")");
        }
    }

    // --------------------------------------------------------------------- Loans

    private void loansMenu() {
        int choice = -1;
        while (choice != 0) {
            System.out.println();
            System.out.println("--- EMPRUNTS ---");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Emprunts en cours");
            System.out.println("4. Emprunts en retard");
            System.out.println("0. Retour");
            choice = in.readInt("Votre choix");
            switch (choice) {
                case 1 -> safe(this::borrow);
                case 2 -> safe(this::giveBack);
                case 3 -> safe(() -> printLoans(loanService.listActive()));
                case 4 -> safe(() -> printLoans(loanService.listOverdue()));
                case 0 -> { }
                default -> System.out.println("Choix invalide.");
            }
        }
    }

    private void borrow() {
        int studentId = in.readInt("ID de l'etudiant");
        int bookId = in.readInt("ID du livre");
        Loan loan = loanService.borrowBook(studentId, bookId);
        System.out.println("Emprunt enregistre (id " + loan.getId() + "). Retour prevu le " + loan.getDueDate() + ".");
    }

    private void giveBack() {
        Loan loan = loanService.returnBook(in.readInt("ID de l'emprunt"));
        System.out.println("Retour enregistre le " + loan.getReturnDate()
                + ". Penalite : " + loan.getPenalty() + " FCFA.");
    }

    private void printLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("Aucun emprunt.");
            return;
        }
        loans.forEach(this::printLoan);
    }

    private void printLoan(Loan l) {
        String state = l.getReturnDate() == null ? "en cours" : "rendu le " + l.getReturnDate();
        long late = loanService.lateDays(l);
        System.out.println("#" + l.getId() + " etudiant " + l.getStudentId() + ", livre " + l.getBookId()
                + ", emprunte le " + l.getLoanDate() + ", retour prevu le " + l.getDueDate()
                + ", " + state
                + (late > 0 ? ", retard : " + late + " jour(s)" : "")
                + (l.getPenalty() > 0 ? ", penalite : " + l.getPenalty() + " FCFA" : ""));
    }

    // ---------------------------------------------------------------- Statistics

    private void showStatistics() {
        System.out.println();
        System.out.println("--- Les 5 livres les plus empruntes ---");
        printRanking(statsService.topBorrowedBooks(5));

        System.out.println();
        System.out.println("--- Emprunts par categorie ---");
        printRanking(statsService.loansByCategory());

        System.out.println();
        System.out.println("--- Les 5 etudiants les plus actifs ---");
        printRanking(statsService.topStudents(5));

        System.out.println();
        System.out.println("--- Taux d'occupation du fonds ---");
        System.out.println(String.format(Locale.FRANCE, "%.1f %%", statsService.occupancyRate()));
    }

    private void printRanking(List<StatRow> rows) {
        int rank = 1;
        for (StatRow r : rows) {
            System.out.println(rank + ". " + r.getLabel() + " : " + r.getTotal());
            rank++;
        }
    }
}
package library.database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import library.model.Admin;
import library.model.Author;
import library.model.Book;
import library.model.Comment;
import library.model.Like;
import library.model.Membership;
import library.model.PdfContent;
import library.model.PptContent;
import library.model.AudioContent;
import library.model.Share;
import library.model.ViewRecord;
import library.model.Viewer;

public class LibraryRepository {
    private static final LibraryRepository INSTANCE = new LibraryRepository();

    private final List<Runnable> listeners;
    private final List<Admin> admins;
    private final List<Author> authors;
    private final List<Book> books;
    private final List<Viewer> viewers;
    private final List<Membership> memberships;
    private final List<Comment> comments;
    private final List<Like> likes;
    private final List<Share> shares;
    private final List<ViewRecord> views;

    private int currentViewerId;

    private LibraryRepository() {
        listeners = new ArrayList<>();
        admins = new ArrayList<>();
        authors = new ArrayList<>();
        books = new ArrayList<>();
        viewers = new ArrayList<>();
        memberships = new ArrayList<>();
        comments = new ArrayList<>();
        likes = new ArrayList<>();
        shares = new ArrayList<>();
        views = new ArrayList<>();

        seedData();
    }

    public static LibraryRepository getInstance() {
        return INSTANCE;
    }

    public void addChangeListener(Runnable listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    private void seedData() {
        admins.add(new Admin(1, "System Admin", "admin", "admin123"));

        Author authorOne = new Author(1, "Dr. Hana Tesfaye", "PhD");
        Author authorTwo = new Author(2, "Prof. Samuel Bekele", "Professor");
        authors.add(authorOne);
        authors.add(authorTwo);

        Book bookOne = new Book(1001, "Java OOP Basics", "Programming", 1, 2026, authorOne);
        bookOne.addContent(new PdfContent(1, "java-oop-basics.pdf", "files/java-oop-basics.pdf", 1.5));
        Book bookTwo = new Book(1002, "Software Design", "Computer Science", 2, 2025, authorTwo);
        bookTwo.addContent(new PptContent(2, "software-design.ppt", "files/software-design.ppt", 3.2));
        Book bookThree = new Book(1003, "Library Audio Guide", "Reference", 1, 2026, authorOne);
        bookThree.addContent(new AudioContent(3, "library-audio-guide.mp3", "files/library-audio-guide.mp3", 4.6));
        books.add(bookOne);
        books.add(bookTwo);
        books.add(bookThree);

        Viewer viewerOne = new Viewer(1, "Beth Nega", "beth@gmail.com");
        Viewer viewerTwo = new Viewer(2, "Daniel Worku", "daniel@gmail.com");
        viewers.add(viewerOne);
        viewers.add(viewerTwo);
        currentViewerId = viewerOne.getViewerId();

        memberships.add(new Membership(1, "2026-01-01", "2026-12-31", "Active", viewerOne));
        memberships.add(new Membership(2, "2026-02-01", "2026-11-30", "Suspended", viewerTwo));

        comments.add(new Comment(1, viewerOne, bookTwo, "Very helpful material", "2026-05-05"));
        likes.add(new Like(1, viewerOne, bookOne, "2026-05-05"));
        shares.add(new Share(1, viewerTwo, bookThree, "WhatsApp", "2026-05-05"));
        views.add(new ViewRecord(1, viewerOne, bookOne, "2026-05-05"));
    }

    public List<Author> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public List<Book> getBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Viewer> getViewers() {
        return Collections.unmodifiableList(viewers);
    }

    public List<Membership> getMemberships() {
        return Collections.unmodifiableList(memberships);
    }

    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    public List<Like> getLikes() {
        return Collections.unmodifiableList(likes);
    }

    public List<Share> getShares() {
        return Collections.unmodifiableList(shares);
    }

    public List<ViewRecord> getViews() {
        return Collections.unmodifiableList(views);
    }

    public Viewer getCurrentViewer() {
        return findViewerById(currentViewerId);
    }

    public void setCurrentViewerId(int viewerId) {
        if (findViewerById(viewerId) != null) {
            currentViewerId = viewerId;
            notifyListeners();
        }
    }

    public void addAuthor(Author author) {
        authors.add(author);
        notifyListeners();
    }

    public void updateAuthor(Author updatedAuthor) {
        Author author = findAuthorById(updatedAuthor.getAuthorId());
        if (author != null) {
            author.setFullName(updatedAuthor.getFullName());
            author.setTitle(updatedAuthor.getTitle());
            notifyListeners();
        }
    }

    public void deleteAuthor(int authorId) {
        Author author = findAuthorById(authorId);
        if (author == null) {
            return;
        }

        for (Book book : books) {
            if (book.getAuthor() != null && book.getAuthor().getAuthorId() == authorId) {
                throw new IllegalStateException("Cannot delete author with assigned books.");
            }
        }

        authors.remove(author);
        notifyListeners();
    }

    public void addBook(Book book) {
        books.add(book);
        notifyListeners();
    }

    public void updateBook(Book updatedBook, String contentType) {
        Book book = findBookById(updatedBook.getBookId());
        if (book != null) {
            book.setTitle(updatedBook.getTitle());
            book.setSubjectCategory(updatedBook.getSubjectCategory());
            book.setVersionNumber(updatedBook.getVersionNumber());
            book.setYearPublished(updatedBook.getYearPublished());
            book.setAuthor(updatedBook.getAuthor());
            book.getContents().clear();
            book.addContent(createContentByType(updatedBook.getBookId(), updatedBook.getTitle(), contentType));
            notifyListeners();
        }
    }

    public void deleteBook(int bookId) {
        Book book = findBookById(bookId);
        if (book == null) {
            return;
        }

        comments.removeIf(comment -> comment.getBook() != null && comment.getBook().getBookId() == bookId);
        likes.removeIf(like -> like.getBook() != null && like.getBook().getBookId() == bookId);
        shares.removeIf(share -> share.getBook() != null && share.getBook().getBookId() == bookId);
        views.removeIf(view -> view.getBook() != null && view.getBook().getBookId() == bookId);
        books.remove(book);
        notifyListeners();
    }

    public void addViewer(Viewer viewer) {
        viewers.add(viewer);
        if (viewers.size() == 1) {
            currentViewerId = viewer.getViewerId();
        }
        notifyListeners();
    }

    public void updateViewer(Viewer updatedViewer) {
        Viewer viewer = findViewerById(updatedViewer.getViewerId());
        if (viewer != null) {
            viewer.setFullName(updatedViewer.getFullName());
            viewer.setGmailAddress(updatedViewer.getGmailAddress());
            notifyListeners();
        }
    }

    public void deleteViewer(int viewerId) {
        Viewer viewer = findViewerById(viewerId);
        if (viewer == null) {
            return;
        }

        comments.removeIf(comment -> comment.getViewer() != null && comment.getViewer().getViewerId() == viewerId);
        likes.removeIf(like -> like.getViewer() != null && like.getViewer().getViewerId() == viewerId);
        shares.removeIf(share -> share.getViewer() != null && share.getViewer().getViewerId() == viewerId);
        views.removeIf(view -> view.getViewer() != null && view.getViewer().getViewerId() == viewerId);
        memberships.removeIf(membership -> membership.getViewer() != null && membership.getViewer().getViewerId() == viewerId);
        viewers.remove(viewer);

        if (currentViewerId == viewerId) {
            currentViewerId = viewers.isEmpty() ? 0 : viewers.get(0).getViewerId();
        }
        notifyListeners();
    }

    public void addMembership(Membership membership) {
        memberships.add(membership);
        notifyListeners();
    }

    public void updateMembership(Membership updatedMembership) {
        Membership membership = findMembershipById(updatedMembership.getMembershipId());
        if (membership != null) {
            membership.setStartDate(updatedMembership.getStartDate());
            membership.setEndDate(updatedMembership.getEndDate());
            membership.setStatus(updatedMembership.getStatus());
            membership.setViewer(updatedMembership.getViewer());
            notifyListeners();
        }
    }

    public void deleteMembership(int membershipId) {
        memberships.removeIf(membership -> membership.getMembershipId() == membershipId);
        notifyListeners();
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        notifyListeners();
    }

    public void addLike(Like like) {
        likes.add(like);
        notifyListeners();
    }

    public void addShare(Share share) {
        shares.add(share);
        notifyListeners();
    }

    public void addView(ViewRecord view) {
        views.add(view);
        notifyListeners();
    }

    public void updateComment(Comment updatedComment) {
        Comment comment = findCommentById(updatedComment.getCommentId());
        if (comment != null) {
            comment.setViewer(updatedComment.getViewer());
            comment.setBook(updatedComment.getBook());
            comment.setMessage(updatedComment.getMessage());
            comment.setCommentDate(updatedComment.getCommentDate());
            notifyListeners();
        }
    }

    public void updateLike(Like updatedLike) {
        Like like = findLikeById(updatedLike.getLikeId());
        if (like != null) {
            like.setViewer(updatedLike.getViewer());
            like.setBook(updatedLike.getBook());
            like.setLikeDate(updatedLike.getLikeDate());
            notifyListeners();
        }
    }

    public void updateShare(Share updatedShare) {
        Share share = findShareById(updatedShare.getShareId());
        if (share != null) {
            share.setViewer(updatedShare.getViewer());
            share.setBook(updatedShare.getBook());
            share.setPlatform(updatedShare.getPlatform());
            share.setShareDate(updatedShare.getShareDate());
            notifyListeners();
        }
    }

    public void updateView(ViewRecord updatedView) {
        ViewRecord view = findViewById(updatedView.getViewId());
        if (view != null) {
            view.setViewer(updatedView.getViewer());
            view.setBook(updatedView.getBook());
            view.setViewDate(updatedView.getViewDate());
            notifyListeners();
        }
    }

    public void deleteInteraction(String type, int id) {
        switch (type) {
            case "Comment":
                comments.removeIf(comment -> comment.getCommentId() == id);
                break;
            case "Like":
                likes.removeIf(like -> like.getLikeId() == id);
                break;
            case "Share":
                shares.removeIf(share -> share.getShareId() == id);
                break;
            case "View":
                views.removeIf(view -> view.getViewId() == id);
                break;
            default:
                break;
        }
        notifyListeners();
    }

    public Author findAuthorById(int authorId) {
        for (Author author : authors) {
            if (author.getAuthorId() == authorId) {
                return author;
            }
        }
        return null;
    }

    public Author findAuthorByName(String fullName) {
        if (fullName == null) {
            return null;
        }
        for (Author author : authors) {
            if (author.getFullName() != null && author.getFullName().equalsIgnoreCase(fullName.trim())) {
                return author;
            }
        }
        return null;
    }

    public int nextAuthorId() {
        int maxId = 0;
        for (Author author : authors) {
            if (author.getAuthorId() > maxId) {
                maxId = author.getAuthorId();
            }
        }
        return maxId + 1;
    }

    public Author findOrCreateAuthor(String fullName) {
        Author existingAuthor = findAuthorByName(fullName);
        if (existingAuthor != null) {
            return existingAuthor;
        }

        Author newAuthor = new Author(nextAuthorId(), fullName.trim(), "Mr.");
        authors.add(newAuthor);
        notifyListeners();
        return newAuthor;
    }

    public Book findBookById(int bookId) {
        for (Book book : books) {
            if (book.getBookId() == bookId) {
                return book;
            }
        }
        return null;
    }

    public Viewer findViewerById(int viewerId) {
        for (Viewer viewer : viewers) {
            if (viewer.getViewerId() == viewerId) {
                return viewer;
            }
        }
        return null;
    }

    public Membership findMembershipById(int membershipId) {
        for (Membership membership : memberships) {
            if (membership.getMembershipId() == membershipId) {
                return membership;
            }
        }
        return null;
    }

    public Comment findCommentById(int commentId) {
        for (Comment comment : comments) {
            if (comment.getCommentId() == commentId) {
                return comment;
            }
        }
        return null;
    }

    public Like findLikeById(int likeId) {
        for (Like like : likes) {
            if (like.getLikeId() == likeId) {
                return like;
            }
        }
        return null;
    }

    public Share findShareById(int shareId) {
        for (Share share : shares) {
            if (share.getShareId() == shareId) {
                return share;
            }
        }
        return null;
    }

    public ViewRecord findViewById(int viewId) {
        for (ViewRecord view : views) {
            if (view.getViewId() == viewId) {
                return view;
            }
        }
        return null;
    }

    public boolean isAuthorIdUsed(int authorId) {
        return findAuthorById(authorId) != null;
    }

    public boolean isBookIdUsed(int bookId) {
        return findBookById(bookId) != null;
    }

    public boolean isViewerIdUsed(int viewerId) {
        return findViewerById(viewerId) != null;
    }

    public boolean isMembershipIdUsed(int membershipId) {
        return findMembershipById(membershipId) != null;
    }

    public int nextCommentId() {
        return comments.size() + 1;
    }

    public int nextLikeId() {
        return likes.size() + 1;
    }

    public int nextShareId() {
        return shares.size() + 1;
    }

    public int nextViewId() {
        return views.size() + 1;
    }

    public String getInteractionContentType(Book book) {
        if (book == null || book.getContents().isEmpty()) {
            return "";
        }
        return book.getContents().get(0).getContentType();
    }

    public Admin authenticateAdmin(String username, String password) {
        for (Admin admin : admins) {
            if (admin.getUsername().equals(username) && admin.getPassword().equals(password)) {
                return admin;
            }
        }
        return null;
    }

    public Viewer findViewerByGmail(String gmail) {
        if (gmail == null) {
            return null;
        }
        for (Viewer viewer : viewers) {
            if (viewer.getGmailAddress() != null && viewer.getGmailAddress().equalsIgnoreCase(gmail.trim())) {
                return viewer;
            }
        }
        return null;
    }

    public library.model.BookContent createContentByType(int contentId, String baseName, String type) {
        String normalizedName = baseName.toLowerCase().replace(' ', '-');
        switch (type) {
            case "PPT":
                return new PptContent(contentId, normalizedName + ".ppt", "files/" + normalizedName + ".ppt", 2.5);
            case "AUDIO":
                return new AudioContent(contentId, normalizedName + ".mp3", "files/" + normalizedName + ".mp3", 4.0);
            default:
                return new PdfContent(contentId, normalizedName + ".pdf", "files/" + normalizedName + ".pdf", 1.5);
        }
    }
}





import java.util.ArrayList;
import java.util.List;

public class BookAVL {
    private class Node {
        Book book;
        Node left;
        Node right;
        int height;

        Node(Book book) {
            this.book = book;
            this.height = 1;
        }
    }

    private Node root;

    public void insert(Book book) {
        root = insert(root, book);
    }

    private Node insert(Node node, Book book) {
        if (node == null) {
            return new Node(book);
        }
        int compare = book.getIsbn().compareToIgnoreCase(node.book.getIsbn());
        if (compare < 0) {
            node.left = insert(node.left, book);
        } else if (compare > 0) {
            node.right = insert(node.right, book);
        } else {
            node.book = book;
            return node;
        }
        updateHeight(node);
        return balance(node);
    }

    public Book search(String isbn) {
        Node current = root;
        while (current != null) {
            int compare = isbn.compareToIgnoreCase(current.book.getIsbn());
            if (compare == 0) {
                return current.book;
            } else if (compare < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    public void delete(String isbn) {
        root = delete(root, isbn);
    }

    private Node delete(Node node, String isbn) {
        if (node == null) {
            return null;
        }
        int compare = isbn.compareToIgnoreCase(node.book.getIsbn());
        if (compare < 0) {
            node.left = delete(node.left, isbn);
        } else if (compare > 0) {
            node.right = delete(node.right, isbn);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node smallest = findSmallest(node.right);
                node.book = smallest.book;
                node.right = delete(node.right, smallest.book.getIsbn());
            }
        }
        if (node == null) {
            return null;
        }
        updateHeight(node);
        return balance(node);
    }

    private Node findSmallest(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private int height(Node node) {
        if (node == null) {
            return 0;
        }
        return node.height;
    }

    private void updateHeight(Node node) {
        node.height = Math.max(height(node.left), height(node.right)) + 1;
    }

    private int getBalance(Node node) {
        if (node == null) {
            return 0;
        }
        return height(node.left) - height(node.right);
    }


    private Node balance(Node node) {
        int balance = getBalance(node);
        if (balance > 1) {
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (balance < -1) {
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }


    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }


    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    public List<Book> inOrder() {
        List<Book> books = new ArrayList<Book>();
        inOrder(root, books);
        return books;
    }

    private void inOrder(Node node, List<Book> books) {
        if (node == null) {
            return;
        }
        inOrder(node.left, books);
        books.add(node.book);
        inOrder(node.right, books);
    }
}

package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.BookLoan;

/**
 * JDBC implementation of {@link BookRepository} supporting atomic borrows, returns, and loan history.
 */
public class JdbcBookDao implements BookRepository {

    /**
     * Creates a JDBC book DAO.
     */
    public JdbcBookDao() {
    }

    @Override
    public Optional<Book> findById(String id) {
        String sql = "SELECT b.call_number, b.borrower_number, b.title, b.author, b.loan_date, "
                + "s.full_name AS borrower_name "
                + "FROM books b LEFT JOIN students s ON b.borrower_number = s.student_number "
                + "WHERE b.call_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load book.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Book> findAll() {
        return search(null, null);
    }

    @Override
    public List<Book> search(String keyword, String availability) {
        StringBuilder sql = new StringBuilder(
                "SELECT b.call_number, b.borrower_number, b.title, b.author, b.loan_date, "
                + "s.full_name AS borrower_name "
                + "FROM books b LEFT JOIN students s ON b.borrower_number = s.student_number WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (b.call_number LIKE ? OR b.title LIKE ? OR b.author LIKE ? OR s.full_name LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if ("available".equalsIgnoreCase(availability)) {
            sql.append(" AND b.borrower_number IS NULL");
        } else if ("borrowed".equalsIgnoreCase(availability)) {
            sql.append(" AND b.borrower_number IS NOT NULL");
        }
        sql.append(" ORDER BY b.call_number ASC");

        List<Book> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search books.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Book> findByBorrower(String studentNumber) {
        String sql = "SELECT b.call_number, b.borrower_number, b.title, b.author, b.loan_date, "
                + "s.full_name AS borrower_name "
                + "FROM books b LEFT JOIN students s ON b.borrower_number = s.student_number "
                + "WHERE b.borrower_number = ? ORDER BY b.loan_date DESC";
        List<Book> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load borrowed books.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Book entity) {
        String sql = "INSERT INTO books (call_number, borrower_number, title, author, loan_date) "
                + "VALUES (?, NULL, ?, ?, NULL)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getCallNumber());
            ps.setString(2, entity.getTitle());
            ps.setString(3, entity.getAuthor());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create book.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalCallNumber, Book updated) {
        String sql = "UPDATE books SET call_number = ?, title = ?, author = ? WHERE call_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, updated.getCallNumber());
            ps.setString(2, updated.getTitle());
            ps.setString(3, updated.getAuthor());
            ps.setString(4, originalCallNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update book.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM books WHERE call_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete book.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean borrowBook(String callNumber, String studentNumber, String studentNameSnapshot, LocalDate loanDate) {
        // Guarding on borrower_number IS NULL atomically prevents concurrent double-borrowing.
        String updateSql = "UPDATE books SET borrower_number = ?, loan_date = ? "
                + "WHERE call_number = ? AND borrower_number IS NULL";
        String historySql = "INSERT INTO book_loans "
                + "(book_call_number, student_number, student_name_snapshot, borrowed_at, returned_at) "
                + "VALUES (?, ?, ?, ?, NULL)";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = DatabaseConnection.prepare(conn, updateSql);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, historySql)) {
                Date sqlDate = Date.valueOf(loanDate);
                psUpdate.setString(1, studentNumber);
                psUpdate.setDate(2, sqlDate);
                psUpdate.setString(3, callNumber);
                if (psUpdate.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
                psHist.setString(1, callNumber);
                psHist.setString(2, studentNumber);
                psHist.setString(3, studentNameSnapshot);
                psHist.setDate(4, sqlDate);
                psHist.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to record book loan.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean returnBook(String callNumber, LocalDate returnDate) {
        String updateSql = "UPDATE books SET borrower_number = NULL, loan_date = NULL "
                + "WHERE call_number = ? AND borrower_number IS NOT NULL";
        String historySql = "UPDATE book_loans SET returned_at = ? "
                + "WHERE book_call_number = ? AND returned_at IS NULL";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = DatabaseConnection.prepare(conn, updateSql);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, historySql)) {
                psUpdate.setString(1, callNumber);
                if (psUpdate.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
                psHist.setDate(1, Date.valueOf(returnDate));
                psHist.setString(2, callNumber);
                psHist.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to record book return.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int releaseAllByStudent(String studentNumber, LocalDate returnDate) {
        String updateBooks = "UPDATE books SET borrower_number = NULL, loan_date = NULL WHERE borrower_number = ?";
        String closeHistory = "UPDATE book_loans SET returned_at = ? WHERE student_number = ? AND returned_at IS NULL";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBooks = DatabaseConnection.prepare(conn, updateBooks);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, closeHistory)) {
                psHist.setDate(1, Date.valueOf(returnDate));
                psHist.setString(2, studentNumber);
                psHist.executeUpdate();
                psBooks.setString(1, studentNumber);
                int count = psBooks.executeUpdate();
                conn.commit();
                return count;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to release student's borrowed books.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<BookLoan> findHistoryByCallNumber(String callNumber) {
        String sql = "SELECT h.id, h.book_call_number, b.title, h.student_number, "
                + "h.student_name_snapshot, h.borrowed_at, h.returned_at "
                + "FROM book_loans h LEFT JOIN books b ON h.book_call_number = b.call_number "
                + "WHERE h.book_call_number = ? ORDER BY h.borrowed_at DESC, h.id DESC";
        List<BookLoan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, callNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapLoanRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load book loan history.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<BookLoan> findRecentHistory(int limit) {
        String sql = "SELECT h.id, h.book_call_number, b.title, h.student_number, "
                + "h.student_name_snapshot, h.borrowed_at, h.returned_at "
                + "FROM book_loans h LEFT JOIN books b ON h.book_call_number = b.call_number "
                + "ORDER BY h.id DESC LIMIT ?";
        List<BookLoan> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, Math.max(1, Math.min(limit, 100)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapLoanRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load recent book loans.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countHistoryByCallNumber(String callNumber) {
        String sql = "SELECT COUNT(*) FROM book_loans WHERE book_call_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, callNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count loan history entries.", ex, ex.getErrorCode());
        }
    }

    private static Book mapRow(ResultSet rs) throws SQLException {
        Date loanDate = rs.getDate("loan_date");
        Book book = new Book(
                rs.getString("call_number"),
                rs.getString("borrower_number"),
                rs.getString("title"),
                rs.getString("author"),
                loanDate != null ? loanDate.toLocalDate() : null);
        book.setBorrowerName(rs.getString("borrower_name"));
        return book;
    }

    private static BookLoan mapLoanRow(ResultSet rs) throws SQLException {
        Date borrowed = rs.getDate("borrowed_at");
        Date returned = rs.getDate("returned_at");
        return new BookLoan(
                rs.getInt("id"),
                rs.getString("book_call_number"),
                rs.getString("title"),
                rs.getString("student_number"),
                rs.getString("student_name_snapshot"),
                borrowed != null ? borrowed.toLocalDate() : null,
                returned != null ? returned.toLocalDate() : null);
    }
}

# Routes / Menu Mapping

While this application does not use HTTP routes, the Console Menu options act as the "routes" for user workflows.

## Auth Menu (Unauthenticated Users)
| Option | Controller Logic | Invoked Service Method | Purpose |
| ------ | ---------------- | ---------------------- | ------- |
| `1` | `handleLogin()` | `authService.login()` | Authenticate user and set `currentUser` |
| `2` | `handleRegister()` | `authService.register()` | Create a new user record |
| `3` | `System.exit(0)` | N/A | Exit the application |

## Main Menu (All Authenticated Users)
| Option | Controller Logic | Invoked Service Method | Purpose |
| ------ | ---------------- | ---------------------- | ------- |
| `1` | `viewAllBooks()` | `libraryService.getAllBooks()` | Print all books in catalog |
| `2` | `searchBooks()` | `libraryService.searchBooks()` | Search books by title/author |
| `6` | `currentUser = null` | N/A | Log out user and return to Auth Menu |

## Main Menu (Admin specific)
| Option | Controller Logic | Invoked Service Method | Purpose |
| ------ | ---------------- | ---------------------- | ------- |
| `3` | `addBook()` | `libraryService.addNewBook()` | Add a new book to the catalog |
| `4` | N/A | N/A | View All Issues (Placeholder) |

## Main Menu (Student specific)
| Option | Controller Logic | Invoked Service Method | Purpose |
| ------ | ---------------- | ---------------------- | ------- |
| `3` | `issueBook()` | `libraryService.issueBook()` | Issue a book (max 3 allowed) |
| `4` | `returnBook()` | `libraryService.returnBook()` | Return an issued book |
| `5` | `viewMyIssues()`| `libraryService.getStudentIssues()`| View user's own issue records |

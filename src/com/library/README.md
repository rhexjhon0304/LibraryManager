LibraryManager

Rhex Jhon N. Ambos
CSIT227-G7

Features

Create, update, remove, filter, and reset book and magazine entries within an interactive table display.

Check out and return items while keeping track of borrower names and current availability.

Verify user inputs (including mandatory fields and valid numeric years) and display descriptive pop-up warnings for incorrect data or unselected rows.

Export and import library records via CSV files under the File menu, close the application from the menu bar, and sort table entries by clicking on column headers.

How to Run

Import or open the project directory in IntelliJ IDEA and confirm that a valid JDK is configured under your project settings.

Execute LibraryConsoleTest first if you wish to verify the console output for the core Library methods.

Launch MainFrame (or Main) to open the graphical interface and interact with the application.

Reflection
Developing this personal library application helped me connect object-oriented programming concepts to a functional Java Swing interface. I began by building the core model classes, though deciding where to place input validation checks required a bit of trial and error. Working with the table component proved to be the trickiest part; whenever I filtered or sorted rows, the selected table index no longer matched the underlying list index, forcing me to look up items by their ID and refresh the table model after changes. Handling edge cases—such as blank fields, invalid years, or clicking edit and borrow without selecting a row—also required clear warning dialogs to prevent errors.

Separating the underlying data management from the user interface made the code much cleaner to maintain, even if setting up the extra layer initially felt like extra work. Verifying the Library class through console tests helped catch logic bugs early before wiring up the GUI, while adding CSV file saving and loading with proper exception handling showed me how to persist data across sessions. Making regular Git commits inside IntelliJ also kept my progress organized as features came together. Throughout the project, encapsulation kept attributes private behind validated setters, inheritance allowed Book and Magazine to extend LibraryItem, polymorphism enabled the collection to handle distinct item types uniformly, and abstraction established clear structural contracts. While a few minor edge cases still required careful testing toward the end, building the system gave me a much stronger grasp of how these principles work together in practice.
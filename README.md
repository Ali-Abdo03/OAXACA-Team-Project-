# Team Project

This repository has been created to store your Team Project.

You may edit it as you like, but please do not remove the default topics or the project members list. These need to stay as currently defined in order for your lecturer to be able to find and mark your work.

29/01/2025 : Chris - I have initialised the maven project so that the team can start actually working. I have also created some other smaller issues and organised the issue board.

TODO:
- All files like Pom.xml need setting up correctly 
- User stories need to be broken down into smaller issues with requirements and deliverables

29/01/2025 : Ali - I have created the database schema for the menu and inserted sample menu items into the tables. The database includes the following:

    Table: MenuItem
    Columns: id, name, category, price, description
    Sample Data: Added 3 starters, 3 mains, and 3 drinks to the MenuItem table.
    
    To set up the database in your local MySQL instance:
    Download the SQL script provided in the database/ folder.
    Import the script into your MySQL database using MySQL Workbench or any MySQL client.
    The script will create the necessary tables and populate them with the menu data automatically.
    Once imported, the database will be ready to use with the pre-populated menu items for your development environment.

30/0/2025: Chris - Created MenuController class and its test class. Written out the first parts of the class and 4 JUnit tests.

03/02/2025: Emre - Created MenuFilter class to filter menu items by category and price range. Also created its test class with 4 JUnit tests.

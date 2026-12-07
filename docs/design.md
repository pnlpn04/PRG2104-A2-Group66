### Design (write before your first AI prompt)
Date: 7 December 2026

### 1. Project Overview
Dataset 4: NYC Restaurants - Food Ordering & Delivery
Group parameters:
G = 66; N = 4; AGG = Mean; P = 30%; Q4 twist = repeat; 
Selected Distinction Challenge = D3 (Single-Pass Streaming)

### 2. Package Structure and Data Model
We will separate our program into different packages to keep the code organised, maintainable and reusable.
- model: Defines the immutable Order case class and ParseError ADT
- io: Handles the CSV loading, parsing, validation and data quality counts
- analysis: Contains Q1 to Q4 and reusable generic helpers
- report: Formats the analytical results
- Main.scala: Connects all components without containing analytical logic

We will maintain one-way dependencies between packages and analysis package will not depend on io or report.
Additionally, customer ID, restaurant name, cuisine type and day category will be represented as Strings, while order cost and delivery time will be Doubles.

### 3. OOP and Error Handling
We will use a common Analysis[R] trait with a name and run(rows: Seq[Order]): R method. Q1–Q4 will implement this trait with a common result type, allowing Main to execute them from one collection through subtype polymorphism.
For parametric polymorphism, we will use a generic ranking method with an Ordering bound that can be reused in Q1 and Q3 to reduce code duplication.
Not only that, we will define a sealed ParseError ADT with WrongColumnCount, MissingField, InvalidNumber and DuplicateRecord cases. We will use Either, Source and Using for safe CSV processing, support RFC 4180 records and report read, accepted and rejected counts while avoiding unsafe .get, null and unhandled exceptions. Also, unused fields such as rating will not affect field validation.
We will use immutable collections such as List, Map and Set, together with collection methods such as map, filter, groupBy and sortBy instead of index-based loops. We will also use named constants, appropriate naming conventions and ScalaDoc for public types and methods.

### 4. Analytical Questions
- Q1 (Top 4): Identify the four restaurants with the highest total order value
- Q2 (Mean): Calculate the average order cost for each cuisine type
- Q3 (30%): Identify the top 30% of restaurants by average order cost whose average delivery time is below the mean of all restaurant-level delivery averages
- Q4 (Repeat): Calculate the percentage of distinct customers who placed orders in more than one distinct day category (Weekday and Weekend)
  The selected columns will be declared in submission.json and all calculations and results will follow the specified ranking, rounding and output rules

### 5. Distinction Challenge and Testing
For D3, we will compare the normal List-based approach with an Iterator-based approach. We will use foldLeft with an immutable accumulator to calculate Q1 and Q2 together in a single pass without storing all rows. After that, we will compare result correctness, execution time and performance under a small JVM heap, while addressing memory usage during duplicate detection.
Lastly, we will develop at least eight main unit tests and three D3-specific tests with manually calculated expected results. 
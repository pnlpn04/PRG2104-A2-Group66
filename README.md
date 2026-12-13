# PRG2104 Assignment 2 — Group 66

- Dataset: 4 - NYC Restaurants (Food Ordering and Delivery)
- Kaggle URL: https://www.kaggle.com/datasets/ahsan81/food-ordering-and-delivery-app-dataset
- Licence: CC0 1.0 Universal - https://creativecommons.org/publicdomain/zero/1.0/
- data/dataset.csv is: the full downloaded file 
- Roles: Architect: Lee Pui Ni (24055691) ; Coder: Loke Xuan Ting (24051641) ; Documenter: Teoh Hui Jing (24054132)
- Group Parameters: Group = 66, N = 4, AGG = Mean, P = 30%, Q4 twist = Repeat, Distinction Challenge = D3

## Analytical Questions
- Q1 (Top 4): Identify the four restaurants with the highest total order value.
- Q2 (Mean): Calculate the average order cost for each cuisine type.
- Q3 (30%): Identify the top 30% of restaurants by average order cost whose average delivery time is below the mean of all restaurant-level delivery averages.
- Q4 (Repeat): Calculate the percentage of distinct customers who placed orders in more than one distinct day category (Weekday and Weekend).

## Q4 Interpretation
17.00% of the distinct customers (204 out of 1,200) placed orders on both weekdays and weekends.


## Distinction Challenge
D3 — Single-Pass Streaming
The streaming implementation uses an Iterator and foldLeft with an immutable accumulator to calculate Q1 and Q2 together in a single pass.
The normal and streaming implementations are compared in terms of their results, runtime and execution under a 64 MB JVM heap.


## How to run
- Compile the project: `sbt clean compile`
- Run the application using the default dataset: `sbt run`
- Run the application using a specified CSV file: `sbt "run data/dataset.csv"`
- Run all automated tests: `sbt test`
- Run the D3 streaming implementation: `sbt "runMain a2.StreamingMain"`
- Compare the normal and streaming implementations: `sbt "runMain a2.D3Benchmark"`


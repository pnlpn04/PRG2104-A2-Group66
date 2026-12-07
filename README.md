# PRG2104 Assignment 2 — Group 66

- Dataset: 4 - NYC Restaurants (Food Ordering and Delivery)
- Kaggle URL: 
- kaggle.com/datasets/ahsan81/food-ordering-and-delivery-app-dataset
- Licence: https://creativecommons.org/publicdomain/zero/1.0/
- data/dataset.csv is: the full downloaded file 
- Roles: Architect: Lee Pui Ni (24055691) ; Coder: Loke Xuan Ting (24051641) ; Documenter: Teoh Hui Jing (24054132)
- Group Parameters: Group = 66, N = 4, AGG = Mean, P = 30%, Q4 twist = Repeat, Distinction Challenge = D3

## Analytical Questions
- Q1 (Top 4): Identify the four restaurants with the highest total order value.
- Q2 (Mean): Calculate the average order cost for each cuisine type.
- Q3 (30%): Identify the top 30% of restaurants by average order cost whose average delivery time is below the mean of all restaurant-level delivery averages.
- Q4 (Repeat): Calculate the percentage of distinct customers who placed orders in more than one distinct day category (Weekday and Weekend).

## Q4 Interpretation

## Distinction Challenge
D3 — Single-Pass Streaming

We will compare the normal List-based approach with an Iterator-based approach using foldLeft to calculate Q1 and Q2 together in a single pass.

## How to run
Run the application: sbt "run data/dataset.csv"

Run the unit tests: sbt test

Compile the project: sbt clean compile

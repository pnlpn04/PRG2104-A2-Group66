For the distinction challenge, we chose D3, which is the Single-Pass Streaming to calculate Q1 and Q2 using a more efficient way of data processing.
Firstly, we use an Iterator inside StreamingLoader.scala to read CSV records one at a time instead of loading the entire dataset into a List.
We use foldLeft with an immutable accumulator to process the records in a single pass.

In StreamingAnalysis.scala, State contains two Maps where restaurantTotals stores the total order cost for each restaurant(Q1) and cuisineTotals stores the total cost and number of orders for each cuisine(Q2).
Furthermore, we use .updated() to update the Maps without modifying the original Maps and Using to ensure that the CSV file is automatically closed after processing.

Next, we created D3Benchmark.scala to compare both implementations.
After manually executing the benchmark five times, the normal and streaming versions took an average of 68.409 ms and 41.629 ms respectively.
Both versions also ran successfully with a maximum heap size of 64 MiB and produced the same Q1 and Q2 results. 
However, runtime may vary between executions.
All seven D3 automated tests passed.

One trade-off is that we use an immutable Set[String] to store previously accepted CSV records for exact duplicate detection. 
Although this requires additional memory as the number of unique records increases, it ensures both versions follow the same data quality rules while avoiding storing all Order objects in a List.

Finally, the streaming implementation can be executed using sbt "runMain a2.StreamingMain".
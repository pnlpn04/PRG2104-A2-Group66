package a2.analysis

/** Provides reusable generic collection operations for analyses. */
object CollectionHelpers:

  /** Returns the first n elements according to the supplied sorting key. */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] =
    xs.sortBy(key).take(n)

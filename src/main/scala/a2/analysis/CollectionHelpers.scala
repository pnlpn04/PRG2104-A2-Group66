package a2.analysis

/** Provides reusable generic collection operations for analyses. */
object CollectionHelpers:

  /** Returns the first n elements according to the supplied sorting key. */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] =
    xs.sortBy(key).take(n)

  /** Calculates the mean of values extracted from a collection. */
  def mean[A](xs: Seq[A])(value: A => Double): Option[Double] =
    val (total, count) = xs.foldLeft((0.0, 0)) {
      case ((sum, count), item) =>
        (sum + value(item), count + 1)
    }

    if count == 0 then None
    else Some(total / count)

  /** Creates a key that sorts high to low, then A-Z */
  def rankingKey(value: Double, name: String): (BigDecimal, String) =
    val rounded = BigDecimal.decimal(value)
      .setScale(2, BigDecimal.RoundingMode.HALF_UP)

    (-rounded, name)

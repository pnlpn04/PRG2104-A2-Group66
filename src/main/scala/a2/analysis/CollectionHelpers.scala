package a2.analysis

/** Common methods shared by different analyses. */
object CollectionHelpers:
  private val DecimalPlaces = 2

  /** Sorts the collection and returns the first n items. */
  def topN[A, K: Ordering](xs: Seq[A], n: Int)(key: A => K): Seq[A] =
    xs.sortBy(key).take(n)

  /** Calculates the average value of a collection. */
  def mean[A](xs: Seq[A])(value: A => Double): Option[Double] =
    val (total, count) = xs.foldLeft((0.0, 0)) {
      case ((sum, count), item) =>
        (sum + value(item), count + 1)
    }

    if count == 0 then None
    else Some(total / count)

  /** Creates a key to rank by rounded value, then by name. */
  def rankingKey(value: Double, name: String): (BigDecimal, String) =
    val rounded = BigDecimal.decimal(value)
      .setScale(DecimalPlaces, BigDecimal.RoundingMode.HALF_UP)

    (-rounded, name)

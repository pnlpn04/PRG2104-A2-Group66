package a2.analysis
import a2.model.Order

/** Defines the common behaviour of all restaurant data analyses. */
trait Analysis[R]:

  /** Returns the name of the analysis. */
  def name: String

  /** Performs an analysis on the accepted orders. */
  def run(rows: Seq[Order]): R

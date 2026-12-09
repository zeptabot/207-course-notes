import java.util.Locale;

/**
 * Exercise (Chapter 13: Refactoring Techniques) — cleaning up a long method.
 *
 * <p>This exercise works differently from most of the others: <strong>the starter
 * code was already correct and {@code OrderSummaryTest} already passed.</strong>
 * The job was to improve the <em>structure</em> of
 * {@link #summarize(String, String[], double[])} without changing what it does,
 * so that every test in {@code OrderSummaryTest} <strong>still passes</strong>.
 * That is the whole point of refactoring: behaviour is preserved, design improves.
 *
 * <p>Refactorings applied to the original single long method:
 *
 * <ul>
 *   <li><em>Split Loop</em> (13.5) — the one loop that both totalled prices and
 *       counted premium items became two loops, each doing one thing.
 *   <li><em>Extract Method</em> (13.2) — each of those loops, the discount rule,
 *       the report formatting and the per-item line are now their own small,
 *       well-named methods.
 *   <li><em>Slide Statements</em> (13.6) — each accumulator is declared right where
 *       it is first used (inside the method that uses it) instead of at the top.
 *   <li><em>Replace magic numbers with named constants</em> — {@code 0.13},
 *       {@code 200.0}, {@code 0.10} and {@code 100.0} are now
 *       {@code private static final} constants whose names explain them.
 * </ul>
 *
 * <p>Relevant reading: 13.2 Extract Method, 13.5 Split Loop, 13.6 Slide
 * Statements.
 */
public class OrderSummary {

  /** An order whose subtotal is strictly greater than this amount gets a discount. */
  private static final double DISCOUNT_THRESHOLD = 200.0;

  /** The fraction of the subtotal taken off a qualifying order (10%). */
  private static final double DISCOUNT_RATE = 0.10;

  /** The tax rate charged on the discounted amount (13%). */
  private static final double TAX_RATE = 0.13;

  /** An item costing at least this much counts as a "premium" item. */
  private static final double PREMIUM_PRICE = 100.0;

  /**
   * Builds a human-readable, multi-line summary of an order.
   *
   * <p>An order gets a 10% discount when its subtotal is more than $200, and tax
   * is then charged on the discounted amount. An item costing $100 or more counts
   * as a "premium" item.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @return the formatted summary, with lines separated by {@code \n}
   */
  public static String summarize(String customer, String[] itemNames, double[] itemPrices) {
    double subtotal = subtotal(itemPrices);
    int premiumCount = countPremiumItems(itemPrices);
    double discount = discountFor(subtotal);
    double taxable = subtotal - discount;
    double tax = taxable * TAX_RATE;
    double total = taxable + tax;
    return formatReport(customer, itemNames, itemPrices, premiumCount, subtotal, discount, tax,
        total);
  }

  /**
   * Adds up the prices of all the items.
   *
   * @param itemPrices the price of each item
   * @return the sum of the prices, 0.0 for an empty order
   */
  private static double subtotal(double[] itemPrices) {
    double subtotal = 0.0;
    for (double price : itemPrices) {
      subtotal += price;
    }
    return subtotal;
  }

  /**
   * Counts the items that cost at least {@link #PREMIUM_PRICE}.
   *
   * @param itemPrices the price of each item
   * @return how many of the items are premium items
   */
  private static int countPremiumItems(double[] itemPrices) {
    int premiumCount = 0;
    for (double price : itemPrices) {
      if (price >= PREMIUM_PRICE) {
        premiumCount++;
      }
    }
    return premiumCount;
  }

  /**
   * Works out the discount an order with the given subtotal earns.
   *
   * @param subtotal the order's subtotal before any discount
   * @return the discount amount, 0.0 if the subtotal does not exceed the threshold
   */
  private static double discountFor(double subtotal) {
    if (subtotal > DISCOUNT_THRESHOLD) {
      return subtotal * DISCOUNT_RATE;
    }
    return 0.0;
  }

  /**
   * Lays out the already-computed figures as the multi-line report.
   *
   * @param customer the customer's name
   * @param itemNames the name of each item, in order
   * @param itemPrices the price of each item, in the same order as {@code itemNames}
   * @param premiumCount how many items are premium items
   * @param subtotal the sum of the item prices
   * @param discount the discount taken off the subtotal
   * @param tax the tax charged on the discounted amount
   * @param total the final amount owed
   * @return the formatted summary, with lines separated by {@code \n}
   */
  private static String formatReport(
      String customer,
      String[] itemNames,
      double[] itemPrices,
      int premiumCount,
      double subtotal,
      double discount,
      double tax,
      double total) {
    StringBuilder report = new StringBuilder();
    report.append("Order summary for ").append(customer).append("\n");
    report.append("----------------------\n");
    for (int i = 0; i < itemNames.length; i++) {
      report.append(formatItemLine(itemNames[i], itemPrices[i]));
    }
    report.append(String.format(Locale.US, "Items: %d\n", itemNames.length));
    report.append(String.format(Locale.US, "Premium items: %d\n", premiumCount));
    report.append(String.format(Locale.US, "Subtotal: $%.2f\n", subtotal));
    report.append(String.format(Locale.US, "Discount: $%.2f\n", discount));
    report.append(String.format(Locale.US, "Tax: $%.2f\n", tax));
    report.append(String.format(Locale.US, "Total: $%.2f", total));
    return report.toString();
  }

  /**
   * Formats one item's line of the report.
   *
   * @param name the item's name
   * @param price the item's price
   * @return {@code "name: $price\n"} with the price to two decimal places
   */
  private static String formatItemLine(String name, double price) {
    return String.format(Locale.US, "%s: $%.2f\n", name, price);
  }
}

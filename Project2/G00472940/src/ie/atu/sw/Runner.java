package ie.atu.sw;


/*  Runner - entry point for the Simplifier application.
 * Big-O: O(1) — delegates all logic to CLI.
 */
public class Runner {
    public static void main(String[] args) {
        CLI cli = new CLI();
        cli.start();
    }
}

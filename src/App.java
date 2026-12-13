public class App {
    public static void main(String[] args) throws Exception {
        // enum = fixed list of allowed values; typos become compile errors instead of hidden bugs.
        // Used for things that rarely change (product categories, countries).
        // Things that change often, like tax rates, are stored as data instead (see TaxRule).
        // enums prevent invalid data, makes code easier to read, groups related options cleanly, and can hold extra data and methods
        // ProductType covers the kinds of things being sold: apps, music, subscriptions, books. These matter because countries tax digital products differently. Some countries tax books at a lower rate than apps.
        // Country covers where the purchase happened, because tax rules are country-specific
       ProductType type = ProductType.MUSIC; // create a variable that can only hold a ProductType, and set it to MUSIC
       System.out.println(type); // prints MUSIC
       Country country = Country.DE; // same idea: a variable that can only hold a Country, set to DE (Germany)
       System.out.println(country); //prints DE


       for (Country c : Country.values()) { //values() is built into every enum; it gives back all values in order
        System.out.println(c); //prints US, DE, GB, JP, one per line
       }
    }
}

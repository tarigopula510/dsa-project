import java.util.*;

public class FeastTogether {

    static class MenuItem {
        int id, price, spice, popularity;
        String name, category;
        boolean isVeg;
        List<String> tags;

        MenuItem(int id, String name, String cat, int price,
                 boolean isVeg, int spice, int pop, String... tags) {

            this.id = id;
            this.name = name;
            this.category = cat;
            this.price = price;
            this.isVeg = isVeg;
            this.spice = spice;
            this.popularity = pop;
            this.tags = new ArrayList<>(Arrays.asList(tags));
        }

        public String toString() {
            return String.format("[%2d] %-25s %-10s Rs.%-4d %s Spice:%d Pop:%d",
                    id, name, category, price, isVeg ? "VEG" : "NON-VEG", spice, popularity);
        }
    }

    // ---------- TRIE ----------
    static class Trie {

        Map<Character, Trie> ch = new HashMap<>();
        Set<Integer> ids = new HashSet<>();

        void insert(String word, int id) {
            Trie node = this;

            for (char c : word.toLowerCase().toCharArray()) {
                node.ch.putIfAbsent(c, new Trie());
                node = node.ch.get(c);
                node.ids.add(id);
            }
        }

        void insertAll(String text, int id) {
            for (String w : text.toLowerCase().split("\\s+"))
                if (w.length() >= 2)
                    insert(w, id);
        }

        Set<Integer> search(String prefix) {

            Trie node = this;

            for (char c : prefix.toLowerCase().toCharArray()) {

                if (!node.ch.containsKey(c))
                    return Collections.emptySet();

                node = node.ch.get(c);
            }

            return node.ids;
        }

        Set<Integer> multiSearch(String query) {

            Set<Integer> result = null;

            for (String w : query.trim().split("\\s+")) {

                Set<Integer> found = search(w);

                if (result == null)
                    result = new HashSet<>(found);
                else
                    result.retainAll(found);
            }

            return result == null ? Collections.emptySet() : result;
        }
    }

    // ---------- CART LINKED LIST ----------
    static class CartNode {
        MenuItem item;
        int qty;
        CartNode next;

        CartNode(MenuItem m) {
            item = m;
            qty = 1;
        }
    }

    static class Cart {

        CartNode head;
        int size;

        CartNode find(int id) {

            for (CartNode c = head; c != null; c = c.next)
                if (c.item.id == id)
                    return c;

            return null;
        }

        void add(MenuItem item) {

            CartNode n = find(item.id);

            if (n != null) {
                n.qty++;
                return;
            }

            CartNode node = new CartNode(item);
            node.next = head;
            head = node;
            size++;
        }

        void changeQty(int id, int delta) {

            CartNode cur = head, prev = null;

            while (cur != null) {

                if (cur.item.id == id) {

                    cur.qty += delta;

                    if (cur.qty <= 0) {

                        if (prev != null)
                            prev.next = cur.next;
                        else
                            head = cur.next;

                        size--;
                    }

                    return;
                }

                prev = cur;
                cur = cur.next;
            }
        }

        int subtotal() {

            int s = 0;

            for (CartNode c = head; c != null; c = c.next)
                s += c.item.price * c.qty;

            return s;
        }

        void clear() {
            head = null;
            size = 0;
        }

        void print() {

            System.out.println("Cart:");

            if (head == null) {
                System.out.println("   (empty)");
                return;
            }

            for (CartNode c = head; c != null; c = c.next)
                System.out.println("   " + c.item.name + " x" + c.qty + " = Rs." + (c.qty * c.item.price));

            int sub = subtotal();
            int tax = (int) (sub * 0.05);

            System.out.println("Subtotal: Rs." + sub);
            System.out.println("Tax: Rs." + tax);
            System.out.println("Delivery: Rs.30");
            System.out.println("Total: Rs." + (sub + tax + 30));
        }
    }

    // ---------- ORDER STACK ----------
    static class OrderStack {

        static class Order {

            String id;
            int total;
            String items;

            Order(String id, int total, String items) {
                this.id = id;
                this.total = total;
                this.items = items;
            }
        }

        Deque<Order> stack = new ArrayDeque<>();

        void push(String id, int total, String items) {
            stack.push(new Order(id, total, items));
        }

        void printAll() {

            if (stack.isEmpty()) {
                System.out.println("No orders yet.");
                return;
            }

            int i = 1;

            for (Order o : stack)
                System.out.println(i++ + ". #" + o.id + " Rs." + o.total + " -> " + o.items);
        }
    }

    // ---------- MERGE SORT ----------
    static <T> List<T> mergeSort(List<T> list, Comparator<T> cmp) {

        if (list.size() <= 1)
            return new ArrayList<>(list);

        int mid = list.size() / 2;

        List<T> left = mergeSort(list.subList(0, mid), cmp);
        List<T> right = mergeSort(list.subList(mid, list.size()), cmp);

        List<T> result = new ArrayList<>();

        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {

            if (cmp.compare(left.get(i), right.get(j)) <= 0)
                result.add(left.get(i++));
            else
                result.add(right.get(j++));
        }

        while (i < left.size())
            result.add(left.get(i++));

        while (j < right.size())
            result.add(right.get(j++));

        return result;
    }

    // ---------- BINARY SEARCH ----------
    static MenuItem binarySearchPrice(List<MenuItem> sorted, int target) {

        if (sorted.isEmpty())
            return null;

        int lo = 0;
        int hi = sorted.size() - 1;
        int best = 0;

        while (lo <= hi) {

            int mid = (lo + hi) / 2;

            if (Math.abs(sorted.get(mid).price - target) <
                    Math.abs(sorted.get(best).price - target))
                best = mid;

            if (sorted.get(mid).price < target)
                lo = mid + 1;
            else
                hi = mid - 1;
        }

        return sorted.get(best);
    }

    // ---------- MENU ----------
    static List<MenuItem> buildMenu() {

        return Arrays.asList(

                new MenuItem(1, "Butter Croissant", "pastries", 85, true, 0, 88, "sweet"),
                new MenuItem(2, "Chocolate Muffin", "pastries", 70, true, 0, 91, "sweet"),
                new MenuItem(3, "Masala Chai", "beverages", 60, true, 2, 98, "spicy"),
                new MenuItem(4, "Butter Chicken", "mains", 280, false, 2, 97, "spicy"),
                new MenuItem(5, "Paneer Tikka", "mains", 260, true, 2, 92, "spicy"),
                new MenuItem(6, "French Fries", "snacks", 100, true, 0, 96, "comfort"),
                new MenuItem(7, "Chocolate Lava Cake", "desserts", 180, true, 0, 93, "sweet"),
                new MenuItem(8, "Mango Lassi", "beverages", 120, true, 0, 93, "sweet"),
                new MenuItem(9, "Greek Salad", "healthy", 180, true, 0, 74, "healthy"),
                new MenuItem(10, "Quinoa Bowl", "healthy", 260, true, 1, 76, "healthy")
        );
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {

        List<MenuItem> menu = buildMenu();

        Map<Integer, MenuItem> itemMap = new HashMap<>();

        for (MenuItem m : menu)
            itemMap.put(m.id, m);

        System.out.println("HashMap Lookup Example:");
        System.out.println(itemMap.get(4));

        PriorityQueue<MenuItem> heap =
                new PriorityQueue<>(Comparator.comparingInt(m -> m.price));

        heap.addAll(menu);

        System.out.println("\nCheapest 3 items:");

        for (int i = 0; i < 3; i++) {

            MenuItem m = heap.poll();

            if (m != null)
                System.out.println(m.name + " Rs." + m.price);
        }

        List<MenuItem> sorted =
                mergeSort(menu, Comparator.comparingInt(m -> m.price));

        System.out.println("\nSorted by price:");

        for (MenuItem m : sorted)
            System.out.println(m.name + " Rs." + m.price);

        MenuItem nearest = binarySearchPrice(sorted, 150);

        System.out.println("\nNearest price to 150:");
        System.out.println(nearest.name + " Rs." + nearest.price);

        System.out.println("\nProgram executed successfully.");
    }
}
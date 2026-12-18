import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public class A {
    static final long MOD = 998244353L;

    static class Order {
        int id;
        int trader;
        int side; // 0 = Buy, 1 = Sell
        long price;
        long qty;
        int seq;

        Order(int id, int trader, int side, long price, long qty, int seq) {
            this.id = id;
            this.trader = trader;
            this.side = side;
            this.price = price;
            this.qty = qty;
            this.seq = seq;
        }

        Order copy() {
            return new Order(id, trader, side, price, qty, seq);
        }
    }

    static class Settlement {
        int settleTick;
        int trader;
        long amount;

        Settlement(int settleTick, int trader, long amount) {
            this.settleTick = settleTick;
            this.trader = trader;
            this.amount = amount;
        }

        Settlement copy() {
            return new Settlement(settleTick, trader, amount);
        }
    }

    static class MarketState {
        long[] cash;
        long[] pendingCash;
        long[] shares;
        long lastPrice;
        long turnover;
        int tickCount;
        int seqCounter;
        List<Order> activeOrders;
        List<Settlement> settlements;

        MarketState(long[] cash, long[] pendingCash, long[] shares, long lastPrice,
                    long turnover, int tickCount, int seqCounter,
                    Map<Integer, Order> ordersById, List<Settlement> settlements) {
            this.cash = cash.clone();
            this.pendingCash = pendingCash.clone();
            this.shares = shares.clone();
            this.lastPrice = lastPrice;
            this.turnover = turnover;
            this.tickCount = tickCount;
            this.seqCounter = seqCounter;

            this.activeOrders = new ArrayList<>();
            for (Order o : ordersById.values()) {
                this.activeOrders.add(o.copy());
            }

            this.settlements = new ArrayList<>();
            for (Settlement s : settlements) {
                this.settlements.add(s.copy());
            }
        }
    }

    // Buy book: highest price first, then oldest (smallest seq)
    static final Comparator<Order> BUY_COMP = (a, b) -> {
        if (a.price != b.price) return Long.compare(b.price, a.price);
        return Integer.compare(a.seq, b.seq);
    };

    // Sell book: lowest price first, then oldest (smallest seq)
    static final Comparator<Order> SELL_COMP = (a, b) -> {
        if (a.price != b.price) return Long.compare(a.price, b.price);
        return Integer.compare(a.seq, b.seq);
    };

    static int T;
    static long BPS;
    static int SETT;
    static long[] cash;
    static long[] pendingCash;
    static long[] shares;
    static long lastPrice;
    static long turnover;
    static int tickCount;
    static int nextOrderId;
    static int seqCounter;

    static TreeSet<Order> buyBook;
    static TreeSet<Order> sellBook;
    static Map<Integer, Order> ordersById;
    static List<Settlement> settlements;
    static Deque<MarketState> history;

    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer st = nextTokenizer(br);
        if (st == null) return;

        int N = Integer.parseInt(st.nextToken());
        T = Integer.parseInt(st.nextToken());
        lastPrice = Long.parseLong(st.nextToken());
        BPS = Long.parseLong(st.nextToken());
        SETT = Integer.parseInt(st.nextToken());

        cash = new long[T + 1];
        pendingCash = new long[T + 1];
        shares = new long[T + 1];

        st = nextTokenizer(br);
        for (int i = 1; i <= T; i++) {
            cash[i] = Long.parseLong(st.nextToken());
        }

        turnover = 0;
        tickCount = 0;
        nextOrderId = 1;
        seqCounter = 0;

        buyBook = new TreeSet<>(BUY_COMP);
        sellBook = new TreeSet<>(SELL_COMP);
        ordersById = new HashMap<>();
        settlements = new ArrayList<>();
        history = new ArrayDeque<>();

        for (int i = 0; i < N; i++) {
            st = nextTokenizer(br);
            int type = Integer.parseInt(st.nextToken());

            if (type == 1) {
                // Limit Order: 1 trader side price qty
                int trader = Integer.parseInt(st.nextToken());
                int side = Integer.parseInt(st.nextToken());
                long price = Long.parseLong(st.nextToken());
                long qty = Long.parseLong(st.nextToken());

                int id = nextOrderId++;
                processLimitOrder(id, trader, side, price, qty);

            } else if (type == 2) {
                // Market Order: 2 trader side qty
                int trader = Integer.parseInt(st.nextToken());
                int side = Integer.parseInt(st.nextToken());
                long qty = Long.parseLong(st.nextToken());

                processMarketOrder(trader, side, qty);

            } else if (type == 3) {
                // Cancel: 3 orderId
                int orderId = Integer.parseInt(st.nextToken());
                removeOrder(orderId);

            } else if (type == 4) {
                // Change: 4 orderId price qty
                int orderId = Integer.parseInt(st.nextToken());
                long newPrice = Long.parseLong(st.nextToken());
                long newQty = Long.parseLong(st.nextToken());

                Order existing = ordersById.get(orderId);
                if (existing != null) {
                    if (existing.price == newPrice && newQty <= existing.qty) {
                        if (newQty == 0) {
                            removeOrder(orderId);
                        } else {
                            // Keeps its place in line (seq unchanged)
                            existing.qty = newQty;
                        }
                    } else {
                        int trader = existing.trader;
                        int side = existing.side;
                        removeOrder(orderId);
                        processLimitOrder(orderId, trader, side, newPrice, newQty);
                    }
                }

            } else if (type == 5) {
                // Save
                history.push(new MarketState(
                    cash, pendingCash, shares, lastPrice,
                    turnover, tickCount, seqCounter, ordersById, settlements
                ));

            } else if (type == 6) {
                // Rollback
                if (!history.isEmpty()) {
                    MarketState saved = history.pop();
                    cash = saved.cash.clone();
                    pendingCash = saved.pendingCash.clone();
                    shares = saved.shares.clone();
                    lastPrice = saved.lastPrice;
                    turnover = saved.turnover;
                    tickCount = saved.tickCount;
                    seqCounter = saved.seqCounter;

                    buyBook.clear();
                    sellBook.clear();
                    ordersById.clear();
                    for (Order o : saved.activeOrders) {
                        Order copy = o.copy();
                        ordersById.put(copy.id, copy);
                        if (copy.side == 0) buyBook.add(copy);
                        else sellBook.add(copy);
                    }

                    settlements.clear();
                    for (Settlement s : saved.settlements) {
                        settlements.add(s.copy());
                    }
                }

            } else if (type == 7) {
                // Tick
                tickCount++;
                Iterator<Settlement> it = settlements.iterator();
                while (it.hasNext()) {
                    Settlement s = it.next();
                    if (s.settleTick == tickCount) {
                        pendingCash[s.trader] -= s.amount;
                        cash[s.trader] += s.amount;
                        it.remove();
                    }
                }
            }
        }

        // Compute Digest
        long digest = 0;
        for (int i = 1; i <= T; i++) {
            long wealth = cash[i] + shares[i] * lastPrice;
            long modWealth = ((wealth % MOD) + MOD) % MOD;
            digest = (digest + (i * modWealth) % MOD) % MOD;
        }

        System.out.print(turnover + " " + digest);
    }

    static void processLimitOrder(int id, int trader, int side, long price, long qty) {
        long rem = match(trader, side, price, qty, true);
        if (rem > 0) {
            Order waiting = new Order(id, trader, side, price, rem, seqCounter++);
            ordersById.put(id, waiting);
            if (side == 0) buyBook.add(waiting);
            else sellBook.add(waiting);
        }
    }

    static void processMarketOrder(int trader, int side, long qty) {
        match(trader, side, 0, qty, false);
    }

    static long match(int trader, int side, long limitPrice, long qty, boolean isLimit) {
        TreeSet<Order> oppBook = (side == 0) ? sellBook : buyBook;

        while (qty > 0 && !oppBook.isEmpty()) {
            Order best = oppBook.first();

            // Check price compatibility for Limit Orders
            if (isLimit) {
                if (side == 0 && best.price > limitPrice) break;
                if (side == 1 && best.price < limitPrice) break;
            }

            // No Self-Trade rule: cancel waiting order and continue
            if (best.trader == trader) {
                removeOrder(best.id);
                continue;
            }

            long tradeQty = Math.min(qty, best.qty);
            long tradePrice = best.price;
            long value = tradePrice * tradeQty;
            long fee = (value * BPS) / 10000L;

            int buyer = (side == 0) ? trader : best.trader;
            int seller = (side == 0) ? best.trader : trader;

            // Shares move immediately
            shares[buyer] += tradeQty;
            shares[seller] -= tradeQty;

            // Money held as pending cash until settleTick
            int settleTick = tickCount + 1 + SETT;
            pendingCash[buyer] -= value;
            settlements.add(new Settlement(settleTick, buyer, -value));

            long sellerProceeds = value - fee;
            pendingCash[seller] += sellerProceeds;
            settlements.add(new Settlement(settleTick, seller, sellerProceeds));

            turnover += sellerProceeds;
            lastPrice = tradePrice;

            qty -= tradeQty;
            best.qty -= tradeQty;

            if (best.qty == 0) {
                removeOrder(best.id);
            }
        }

        return qty;
    }

    static void removeOrder(int orderId) {
        Order o = ordersById.remove(orderId);
        if (o != null) {
            if (o.side == 0) buyBook.remove(o);
            else sellBook.remove(o);
        }
    }

    static StringTokenizer nextTokenizer(BufferedReader br) throws Exception {
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
                return new StringTokenizer(line);
            }
        }
        return null;
    }
}
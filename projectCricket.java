import java.util.*;
public class projectCricket{
    static class Batter { int runs, balls;
        double strikeRate() { return balls == 0 ? 0 : runs * 100.0 / balls; } }
    static final String DEMO = "1 0 4 1 2 0 0 1 W 0 4 1 2 WD 4 6 1 0 1 0 0 1 2 1 4 6 4 1 1 NB 2 0 1 0 W 1 2 4 1 0 2";
    Map<Integer,Batter> players = new LinkedHashMap<>();
    List<String> history = new ArrayList<>();
    List<Integer> scores = new ArrayList<>();
    Queue<Integer> lastSix = new ArrayDeque<>();
    int[] partnerships = new int[10];
    int total, balls, wickets, recentRuns, currentBurst, bestBurst, striker = 1, partner = 2;
    projectCricket() { players.put(1, new Batter()); players.put(2, new Batter()); }
    boolean finished() { return wickets == 10 || balls == 120; }
    void swap() { int temp = striker; striker = partner; partner = temp; }
    void addBall(String event) {
        if (finished()) return;
        boolean extra = event.equals("WD") || event.equals("NB");
        int runs = extra ? 1 : event.equals("W") ? 0 : Integer.parseInt(event);
        history.add(event); total += runs; scores.add(total); partnerships[wickets] += runs;
        currentBurst = Math.max(0, currentBurst + runs - (extra ? 0 : 1));
        bestBurst = Math.max(bestBurst, currentBurst);
        if (extra) return;
        Batter p = players.get(striker); balls++; p.balls++; p.runs += runs;
        lastSix.add(runs); recentRuns += runs;
        if (lastSix.size() > 6) recentRuns -= lastSix.remove();
        if (event.equals("W")) { wickets++;
            if (finished()) return;
            striker = wickets + 2; players.put(striker, new Batter());
        } else if (runs % 2 == 1) swap();
        if (balls % 6 == 0) swap();
    }
    int findScore(int target) {
        int lo = 0, hi = scores.size();
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (scores.get(mid) < target) lo = mid + 1; else hi = mid;
        }
        return lo == scores.size() ? -1 : lo + 1;
    }
    projectCricket undo() {
        projectCricket copy = new projectCricket();
        for (int i = 0; i < history.size() - 1; i++) copy.addBall(history.get(i)); return copy; }
    void report(boolean full) {
        System.out.printf("%d/%d in %d.%d overs | RR %.2f | %s%n", total, wickets, balls/6, balls%6,
            balls == 0 ? 0 : total*6.0/balls, finished() ? "Complete" : "On strike P" + striker);
        if (!full) return;
        players.forEach((id,p) -> System.out.printf("P%d: %d off %d, SR %.2f%n",id,p.runs,p.balls,p.strikeRate()));
        for (int i=0; i<players.size()-1; i++) System.out.println("Stand " + (i+1) + ": " + partnerships[i]);
        System.out.println("Last six: " + lastSix + " = " + recentRuns + " | Best surplus: " + bestBurst);
    }
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in); projectCricket g = new projectCricket();
        System.out.println("0-6 W WD NB | demo, card, analyze, practice, find 30, undo, new, quit");
        while (input.hasNextLine()) {
            String line = input.nextLine().trim().toUpperCase(Locale.ROOT);
            switch (line) {
                case "QUIT": return;
                case "NEW": g = new projectCricket(); break;
                case "UNDO": g = g.undo(); break;
                case "CARD": g.report(true); continue;
                case "ANALYZE": g.analyze(); continue;
                case "PRACTICE": Recursion.practice(); continue;
                case "DEMO": g = new projectCricket(); line = DEMO; break;
                default: if (line.startsWith("FIND ")) {
                        Scanner query = new Scanner(line.substring(5));
                        int target = query.hasNextInt() ? query.nextInt() : 0; int i = g.findScore(target);
                        System.out.println(target < 1 ? "Use find 30" : i < 0 ? "Not reached" : "Delivery " + i);
                        continue;
                    }
            }
            if (!line.equals("NEW") && !line.equals("UNDO")) for (String e : line.split("\\s+")) {
                if (e.matches("[0-6]|W|WD|NB")) g.addBall(e); else System.out.println("Skipped: " + e);
            }
            g.report(line.equals(DEMO));
        }
    }
    void analyze() {
        int n = history.size();
        if (n == 0) { System.out.println("Enter deliveries first."); return; }
        int[] a = new int[n], gain = new int[n]; Map<String,Integer> counts = new LinkedHashMap<>();
        for (int i=0; i<n; i++) {
            String e = history.get(i); counts.merge(e,1,Integer::sum);
            a[i] = Patterns.range(scores,i+1,i+1);
            gain[i] = a[i] - (e.length()==2 ? 0 : 1);
        }
        if (n <= 2000) {
            int best=0, additions=0;
            for (int i=0; i<n; i++) { int sum=0;
                for (int j=i; j<n; j++) { sum+=gain[j]; additions++; best=Math.max(best,sum); }
            }
            if (best != bestBurst) throw new AssertionError();
            System.out.printf("Surplus %d | Brute force %d additions vs Kadane %d%n",best,additions,n);
        }
        System.out.printf("Recursive vs running total: %d vs %d%n",Recursion.sum(a,0,n),total);
        System.out.println("Counts: " + counts + " | Consecutive 4 6: " + String.join(" ",history).contains("4 6"));
        System.out.println("Pair for 10: " + Patterns.pair(a,10) + " | Shortest for 10 (-1 if none): " + Patterns.shortest(a,10));
        int k=Math.min(n,6);
        System.out.println("First "+k+" events: "+scores.get(k-1)+" | Latest legal balls: "+recentRuns);
        int[][] spans={{1,Math.min(3,k)},{Math.max(1,k-3),k}};
        System.out.println("Highlight counts: "+Arrays.toString(Patterns.coverage(k,spans)));
    }
}
class Patterns {
    static int range(List<Integer> s,int l,int r) { return s.get(r-1)-(l==1 ? 0 : s.get(l-2)); }
    static String pair(int[] runs,int target) {
        int[] a=runs.clone(); Arrays.sort(a); int l=0,r=a.length-1;
        while(l<r) { int sum=a[l]+a[r];
            if(sum==target) return a[l]+" + "+a[r];
            if(sum<target) l++; else r--;
        }
        return "none";
    }
    static int shortest(int[] a,int target) {
        int l=0,sum=0,best=a.length+1;
        for(int r=0;r<a.length;r++) { sum+=a[r];
            while(l<=r && sum>=target) { best=Math.min(best,r-l+1); sum-=a[l++]; }
        }
        return best>a.length ? -1 : best;
    }
    static int[] coverage(int n,int[][] spans) {
        int[] d=new int[n+1];
        for(int[] s:spans) { d[s[0]-1]++; d[s[1]]--; }
        for(int i=1;i<n;i++) d[i]+=d[i-1];
        return Arrays.copyOf(d,n);
    }
}
class Recursion {
    static int sum(int[] a,int l,int r) {
        if(r-l<2) return l==r ? 0 : a[l];
        int m=(l+r)/2; return sum(a,l,m)+sum(a,m,r);
    }
    static int factorial(int n) { return n==0 ? 1 : n*factorial(n-1); }
    static int power(int b,int n) { return n==0 ? 1 : b*power(b,n-1); }
    static boolean palindrome(String s,int l,int r) { return l>=r || s.charAt(l)==s.charAt(r) && palindrome(s,l+1,r-1); }
    static int fib(int n) { return n<2 ? n : fib(n-1)+fib(n-2); }
    static int memoFib(int n,int[] m) { if(n<2) return n;
        if(m[n]==0) m[n]=memoFib(n-1,m)+memoFib(n-2,m);
        return m[n]; }
    static void generate(String s,String out,boolean orders) {
        if(s.isEmpty()) { System.out.print("{"+out+"} "); return; } if(!orders) generate(s.substring(1),out,false);
        for(int i=0;i<(orders?s.length():1);i++)
            generate(s.substring(0,i)+s.substring(i+1),out+s.charAt(i),orders);
    }
    static void practice() {
        System.out.print(power(2,3)+" subsets: "); generate("ABC","",false);
        System.out.print("\n"+factorial(3)+" orders: "); generate("ABC","",true);
        System.out.println("\nFibonacci: "+fib(10)+" vs "+memoFib(10,new int[11]));
        System.out.println("414 palindrome: "+palindrome("414",0,2));
    }
}

public class CricketTest {
    public static void main(String[] args) {
        projectCricket g = new projectCricket();
        for (String x : "1 0 WD NB 4 6 0 0 2".split(" ")) g.addBall(x);
        assert g.total == 15 && g.balls == 7;
        assert g.striker == 1 && g.recentRuns == 12;
        assert g.findScore(1) == 1 && g.findScore(16) == -1;
        assert g.undo().total == 13;
        g = new projectCricket();
        for (String x : "4 0 6 W 1".split(" ")) g.addBall(x);
        assert g.bestBurst == 7;
        assert g.partnerships[0] == 10 && g.partnerships[1] == 1;
        assert g.players.get(1).strikeRate() == 250;
        for (int i = 0; i < 9; i++) g.addBall("W");
        assert g.finished() && g.players.size() == 11;
        g = new projectCricket();
        for (int i = 0; i < 120; i++) g.addBall("0");
        assert g.finished() && g.bestBurst == 0;
        assert Recursion.sum(new int[0],0,0)==0;
        assert Recursion.factorial(3)==6 && Recursion.power(2,3)==8;
        assert Recursion.palindrome("414",0,2) && !Recursion.palindrome("416",0,2);
        for (int i=0;i<=15;i++) assert Recursion.fib(i)==Recursion.memoFib(i,new int[16]);
        int[] coverage = Patterns.coverage(6,new int[][]{{1,3},{3,6}});
        assert java.util.Arrays.equals(coverage,new int[]{1,1,2,1,1,1});
        java.util.Random random = new java.util.Random(77);
        String[] tokens = "0 1 2 3 4 5 6 W WD NB".split(" ");
        for (int trial=0;trial<200;trial++) {
            g = new projectCricket();
            int n=random.nextInt(25);
            int[] runs=new int[n];
            int shortest=-1, burst=0;
            boolean pair=false;
            for(int i=0;i<n;i++){
                String event=tokens[random.nextInt(tokens.length)];
                if(g.finished()) break;
                g.addBall(event);
                runs[i]=event.length()==2 ? 1 : event.equals("W") ? 0 : Integer.parseInt(event);
            }
            n=g.history.size();
            runs=java.util.Arrays.copyOf(runs,n);
            for(int i=0;i<n;i++){
                int sum=0, gain=0;
                for(int j=i;j<n;j++){
                    sum+=runs[j];
                    gain+=runs[j]-(g.history.get(j).length()==2?0:1);
                    burst=Math.max(burst,gain);
                    assert Patterns.range(g.scores,i+1,j+1)==sum;
                    if(j>i && runs[i]+runs[j]==10) pair=true;
                    if(sum>=10 && (shortest<0 || j-i+1<shortest)) shortest=j-i+1;
                }
            }
            assert Recursion.sum(runs,0,n)==g.total;
            assert Patterns.shortest(runs,10)==shortest;
            assert !Patterns.pair(runs,10).equals("none")==pair;
            assert g.bestBurst==burst;
        }
        System.out.println("Tests passed with assertions enabled: " + CricketTest.class.desiredAssertionStatus());
    }
}



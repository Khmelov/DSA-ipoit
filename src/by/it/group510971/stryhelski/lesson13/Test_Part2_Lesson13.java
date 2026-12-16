package by.it.group510971.stryhelski.lesson13;

import by.it.HomeWork;
import org.junit.Test;

@SuppressWarnings("NewClassNamingConvention")
public class Test_Part2_Lesson13 extends HomeWork {

    @Test
    public void testGraphA() {
        run("0 -> 1", true).include("0 1");
        run("0 -> 1, 1 -> 2", true).include("0 1 2");
        run("0 -> 2, 1 -> 2, 0 -> 1", true).include("0 1 2");
        run("0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1", true).include("0 1 2 3");
        run("1 -> 3, 2 -> 3, 2 -> 3, 0 -> 1, 0 -> 2", true).include("0 1 2 3");
        run("0 -> 1, 0 -> 2, 0 -> 2, 1 -> 3, 1 -> 3, 2 -> 3", true).include("0 1 2 3");
        run("A -> B, A -> C, B -> D, C -> D", true).include("A B C D");
        run("A -> B, A -> C, B -> D, C -> D, A -> D", true).include("A B C D");
        run("Z -> A", true).include("Z A");
        run("B -> D, A -> C", true).include("A B C D");
        run("D -> A, A -> B, B -> C", true).include("D A B C");
        run("A -> D, B -> D, C -> D", true).include("A B C D");
        run("B -> A, B -> C, A -> D", true).include("B A C D");
        run("X -> Y, X -> Z, A -> B", true).include("A B X Y Z");
        run("1 -> 2, 1 -> 10", true).include("1 10 2");
        run("B -> D, B -> D, D -> E", true).include("B D E");
        run("C -> D, D -> A, C -> B", true).include("C B D A");
        run("D -> E, A -> E, E -> F, B -> C", true).include("A B C D E F");
        run("A -> C, B -> C, C -> E, B -> D, D -> E", true).include("A B C D E");
        run("Z -> X, Y -> X, X -> W, W -> A", true).include("Y Z X W A");
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("A -> A", true).include("yes");
        run("A -> B, B -> A", true).include("yes");
        run("A -> B, C -> D, D -> C", true).include("yes");
        run("X -> Y, Y -> Z, Z -> Z", true).include("yes");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes");
        run("A -> B, A -> B", true).include("no");
        run("A -> C, B -> C, C -> D", true).include("no");
        run("A -> B, D -> E, F -> G", true).include("no");
        run("D -> C, C -> A, D -> B, B -> A", true).include("no");
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("A -> A", true).include("A");
        run("A -> B, B -> A", true).include("AB");
        run("A -> B, B -> C", true).include("A\nB\nC");
        run("B -> A, A -> B, B -> C, C -> D, D -> C", true).include("AB\nCD");
        run("Y -> X, X -> Z, Z -> X", true).include("Y\nXZ");
        run("A -> B, B -> B, B -> C, C -> D, D -> E, E -> C", true).include("A\nB\nCDE");
    }


}
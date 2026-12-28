package by.it.group510972.gorodetskiy.lesson13;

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
        run("B -> C, A -> Z", true).include("A B C Z");
        run("Z -> A, B -> C", true).include("B C Z A");
        run("3 -> 4, 2 -> 4, 1 -> 2, 1 -> 3", true).include("1 2 3 4");
        run("beta -> end, alpha -> beta", true).include("alpha beta end");
        run("A -> B, C -> D, B -> E, D -> E", true).include("A B C D E");
        run("F -> C, F -> E, C -> A, E -> A", true).include("F C E A");
        run("G -> A, G -> B, B -> C, A -> C, C -> D", true).include("G A B C D");
        run("a->d,b->d,c->d,d->e", true).include("a b c d e");
        run("2 -> 3, 10 -> 3, 3 -> 4", true).include("10 2 3 4");
        run("A -> C, C -> B, D -> B, B -> E", true).include("A C D B E");
        run("A -> D, A -> D, B -> C, C -> D, D -> E", true).include("A B C D E");
        run("M -> N, M -> P, N -> Q, P -> R, Q -> S, R -> S", true).include("M N P Q R S");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 20 (сейчас их 8).
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        run("A -> A", true).include("yes").exclude("no");
        run("A -> B, B -> A", true).include("yes").exclude("no");
        run("A -> B, C -> D, D -> C", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D", true).include("no").exclude("yes");
        run("A -> B, A -> B, B -> C", true).include("no").exclude("yes");
        run("A -> B, B -> C, C -> D, D -> B, D -> E", true).include("yes").exclude("no");
        run("F -> E, E -> D, D -> C, C -> B, B -> A", true).include("no").exclude("yes");
        run("F -> E, E -> D, D -> C, C -> B, B -> A, A -> F", true).include("yes").exclude("no");
        run("aa -> bb, ab -> bb, cc -> dd", true).include("no").exclude("yes");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 3).
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        run("B->A, A->B", true).include("AB");
        run("D->C,C->D,B->A,A->B", true).include("AB\nCD");
        run("Z->A,A->B,B->A", true).include("Z\nAB");
        run("F->D,D->F,F->C,D->B", true).include("DF\nB\nC");
        run("A->A,A->B,B->C,C->C", true).include("A\nB\nC");
        run("A->B,B->C,C->A,C->D,D->E,E->D,E->F,F->G,G->F", true).include("ABC\nDE\nFG");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 8 (сейчас их 2).
    }


}

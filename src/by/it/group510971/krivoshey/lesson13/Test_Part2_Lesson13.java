package by.it.group510971.krivoshey.lesson13;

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
        //свои примеры
        run("3 -> 2, 2 -> 1, 1 -> 0", true).include("3 2 1 0");
        run("5 -> 0, 4 -> 0, 5 -> 2, 2 -> 3, 3 -> 1, 4 -> 1", true).include("4 5 0 2 3 1");
        run("0 -> 1, 2 -> 3, 4 -> 5", true).include("0 1 2 3 4 5");
        run("E -> A, D -> A, C -> A, B -> A", true).include("B C D E A");
        run("A -> E, A -> D, A -> C, A -> B", true).include("A B C D E");
        run("C -> A, C -> B, B -> A", true).include("C B A");
        run("B -> D, A -> D, D -> C, D -> E", true).include("A B D C E");
        run("F -> A, A -> B, F -> C, C -> B, B -> D", true).include("F A C B D");
        run("1 -> 4, 2 -> 4, 3 -> 4, 4 -> 5, 4 -> 6, 5 -> 7, 6 -> 7", true).include("1 2 3 4 5 6 7");
        run("Z -> Y, Y -> X, A -> X, X -> B", true).include("A Z Y X B");
        run("A -> C, B -> C, C -> D, C -> E, D -> F, E -> F, B -> F", true).include("A B C D E F");
        run("H -> G, G -> F, A -> F, F -> E, B -> E, E -> D, C -> D", true).include("A B C H G F E D");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 20 (сейчас их 20).
    }

    @Test
    public void testGraphB() {
        run("0 -> 1", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2", true).include("no").exclude("yes");
        run("0 -> 1, 1 -> 2, 2 -> 0", true).include("yes").exclude("no");
        //свои примеры
        run("A -> A", true).include("yes").exclude("no");
        run("0 -> 1, 1 -> 0", true).include("yes").exclude("no");
        run("0 -> 1, 0 -> 2, 1 -> 3, 2 -> 3", true).include("no").exclude("yes");
        run("0 -> 1, 2 -> 3, 3 -> 4, 4 -> 2", true).include("yes").exclude("no");
        run("A -> B, B -> C, C -> D, D -> B", true).include("yes").exclude("no");
        run("A -> B, A -> C, B -> D, C -> D, D -> E, A -> E", true).include("no").exclude("yes");
        run("1 -> 2, 2 -> 3, 3 -> 4, 4 -> 5, 5 -> 6, 6 -> 1", true).include("yes").exclude("no");
        run("1 -> 2, 1 -> 3, 2 -> 4, 3 -> 4, 4 -> 5, 5 -> 6, 3 -> 6", true).include("no").exclude("yes");
        run("5 -> 4, 4 -> 3, 3 -> 2, 2 -> 1, 5 -> 1, 4 -> 1", true).include("no").exclude("yes");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 12 (сейчас их 12).
    }

    @Test
    public void testGraphC() {
        run("1->2, 2->3, 3->1, 3->4, 4->5, 5->6, 6->4", true)
                .include("123\n456");
        run("C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G", true)
                .include("C\nABDHI\nE\nFGK");
        //свои примеры
        run("A->B, B->A", true)
                .include("AB");
        run("A->B, B->C, C->D", true)
                .include("A\nB\nC\nD");
        run("C->B, B->A", true)
                .include("C\nB\nA");
        run("A->B, B->A, B->C, C->D, D->C, D->E", true)
                .include("AB\nCD\nE");
        run("5->4, 4->5, 4->3, 3->2, 2->3, 2->1", true)
                .include("45\n23\n1");
        run("A->B, B->C, C->A, C->D, D->E, E->F, F->D, F->G, G->H, H->G", true)
                .include("ABC\nDEF\nGH");
        //Дополните эти тесты СВОИМИ более сложными примерами и проверьте их работоспособность.
        //Параметр метода run - это ввод. Параметр метода include - это вывод.
        //Общее число примеров должно быть не менее 8 (сейчас их 8).
    }


}
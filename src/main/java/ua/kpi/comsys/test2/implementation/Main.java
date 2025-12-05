package ua.kpi.comsys.test2.implementation;

public class Main {
    public static void main(String[] args) {

        // Число 12345 у десятковій системі
        NumberListImpl a = new NumberListImpl(10);
        a.addLast(1);
        a.addLast(2);
        a.addLast(3);
        a.addLast(4);
        a.addLast(5);

        // Число 678
        NumberListImpl b = new NumberListImpl(10);
        b.addLast(6);
        b.addLast(7);
        b.addLast(8);

        System.out.println("a = " + a);
        System.out.println("b = " + b);

        NumberListImpl sum = NumberListImpl.add(a, b);
        System.out.println("a + b = " + sum);

        NumberListImpl sub = NumberListImpl.subtract(a, b);
        System.out.println("a - b = " + sub);

        NumberListImpl mul = NumberListImpl.multiply(a, b);
        System.out.println("a * b = " + mul);

        NumberListImpl div = NumberListImpl.div(a, b);
        System.out.println("a / b = " + div);

        NumberListImpl mod = NumberListImpl.mod(a, b);
        System.out.println("a % b = " + mod);

        // Зміна системи числення
        NumberListImpl bin = a.changeScale(2);
        System.out.println("a у двійковій системі = " + bin);

        // Побітові операції
        NumberListImpl and = NumberListImpl.and(a, b);
        System.out.println("a AND b = " + and);

        NumberListImpl or = NumberListImpl.or(a, b);
        System.out.println("a OR b = " + or);
    }
}

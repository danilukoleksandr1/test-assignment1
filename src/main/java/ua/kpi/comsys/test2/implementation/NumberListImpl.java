/*
 * Copyright (c) 2014, NTUU KPI, Computer systems department and/or its affiliates. All rights reserved.
 * NTUU KPI PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 *
 *
 */

package ua.kpi.comsys.test2.implementation;

import java.io.File;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import ua.kpi.comsys.test2.NumberList;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Реалізація NumberList як кільцевого двонаправленого списку.
 * Кожен елемент списку — одна цифра у заданій системі числення.
 *
 * Реалізовано:
 *  - кільцевий двонаправлений список (head.prev -> tail, tail.next -> head)
 *  - базові операції: addFirst, addLast, removeFirst, removeLast, get, size, isEmpty
 *  - конвертація у іншу систему: changeScale(newBase)
 *  - арифметичні операції (статичні допоміжні): add, subtract, multiply, div, mod
 *  - логічні операції (and, or) — виконуються через двійкове представлення
 *
 * Данилюк Олександр Віталійович, ІК-33
 */
public class NumberListImpl {
    // Внутрішній вузол для кільцевого двонаправленого списку
    private static class Node {
        int digit;
        Node prev;
        Node next;
        Node(int d) { this.digit = d; }
    }

    private Node head; // старший розряд (ліва/перша цифра). Якщо null — число = 0 (але може містити явний 0)
    private int size;
    private final int base; // основна система числення

    /**
     * Створити порожній список у вказаній базі (base >= 2).
     * Для вашого варіанту base = 10.
     */
    public NumberListImpl(int base) {
        if (base < 2) throw new IllegalArgumentException("Base must be >= 2");
        this.base = base;
        this.head = null;
        this.size = 0;
    }

    // ---------- Базові методи списку ----------
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public int getBase() { return base; }

    // Додає цифру у кінець (молодший розряд — справа)
    public void addLast(int digit) {
        checkDigit(digit);
        Node node = new Node(digit);
        if (head == null) {
            head = node;
            node.next = node.prev = node;
        } else {
            Node tail = head.prev;
            tail.next = node;
            node.prev = tail;
            node.next = head;
            head.prev = node;
        }
        size++;
    }

    // Додає цифру у початок (старший розряд — зліва)
    public void addFirst(int digit) {
        addLast(digit);
        head = head.prev; // зсунути голову на щойно доданий вузол
    }

    // Видалити перший (старший) елемент і повернути його значення
    public int removeFirst() {
        if (isEmpty()) throw new IllegalStateException("List is empty");
        int val = head.digit;
        if (size == 1) {
            head = null;
            size = 0;
            return val;
        }
        Node tail = head.prev;
        Node next = head.next;
        tail.next = next;
        next.prev = tail;
        head = next;
        size--;
        return val;
    }

    // Видалити останній (молодший) елемент і повернути його значення
    public int removeLast() {
        if (isEmpty()) throw new IllegalStateException("List is empty");
        Node tail = head.prev;
        int val = tail.digit;
        if (size == 1) {
            head = null;
            size = 0;
            return val;
        }
        Node newTail = tail.prev;
        newTail.next = head;
        head.prev = newTail;
        size--;
        return val;
    }

    // Отримати цифру за індексом (0 — старший)
    public int get(int index) {
        checkIndex(index);
        Node cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur.digit;
    }

    // Повернути глибоку копію списку
    public NumberListImpl copy() {
        NumberListImpl out = new NumberListImpl(base);
        if (isEmpty()) return out;
        Node cur = head;
        for (int i = 0; i < size; i++) {
            out.addLast(cur.digit);
            cur = cur.next;
        }
        return out;
    }

    // Перетворити у рядок (цифри у звичайному порядку, прибираємо ведучі нулі)
    @Override
    public String toString() {
        if (isEmpty()) return "0";
        StringBuilder sb = new StringBuilder();
        Node cur = head;
        for (int i = 0; i < size; i++) {
            sb.append(digitToChar(cur.digit));
            cur = cur.next;
        }
        String s = sb.toString().replaceFirst("^0+(?!$)", "");
        return s;
    }

    // ---------- Допоміжні приватні методи ----------
    private void checkDigit(int d) {
        if (d < 0 || d >= base) throw new IllegalArgumentException("Digit out of range for base");
    }
    private void checkIndex(int idx) {
        if (idx < 0 || idx >= size) throw new IndexOutOfBoundsException();
    }
    private char digitToChar(int d) {
        if (d < 10) return (char) ('0' + d);
        return (char) ('A' + (d - 10));
    }

    // Повернути масив цифр у порядку старший->молодший
    public int[] toIntArray() {
        int[] arr = new int[size];
        if (isEmpty()) return arr;
        Node cur = head;
        for (int i = 0; i < size; i++) {
            arr[i] = cur.digit;
            cur = cur.next;
        }
        return arr;
    }

    // ---------- Зміна системи числення ----------
    /**
     * Конвертує число з поточної бази у newBase. Повертає новий NumberListImpl.
     * Використаємо "довге ділення" по масиву цифр.
     */
    public NumberListImpl changeScale(int newBase) {
        if (newBase < 2) throw new IllegalArgumentException("newBase must be >=2");
        // Якщо порожній — повертаємо 0 у newBase
        if (isEmpty()) {
            NumberListImpl zero = new NumberListImpl(newBase);
            zero.addLast(0);
            return zero;
        }

        List<Integer> digits = new ArrayList<>();
        Node cur = head;
        for (int i = 0; i < size; i++) {
            digits.add(cur.digit);
            cur = cur.next;
        }
        // обрізати ведучі нулі
        while (digits.size() > 1 && digits.get(0) == 0) digits.remove(0);

        NumberListImpl result = new NumberListImpl(newBase);
        List<Integer> working = new ArrayList<>(digits);
        while (!(working.size() == 1 && working.get(0) == 0)) {
            List<Integer> next = new ArrayList<>();
            int remainder = 0;
            for (int d : working) {
                long curVal = (long) remainder * base + d;
                int q = (int) (curVal / newBase);
                remainder = (int) (curVal % newBase);
                if (!next.isEmpty() || q != 0) next.add(q);
            }
            result.addFirst(remainder); // додаємо як старший, бо ми будуємо зліва
            if (next.isEmpty()) break;
            working = next;
        }
        if (result.isEmpty()) result.addLast(0);
        return result;
    }

    // ---------- Арифметичні операції (статичні допоміжні) ----------
    /**
     * Додавання a + b (в тій же базі). Повертає новий список; операнди не модифікуються.
     */
    public static NumberListImpl add(NumberListImpl a, NumberListImpl b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        if (a.base != b.base) throw new IllegalArgumentException("Bases must be equal");
        int base = a.base;

        int[] A = reverse(a.toIntArray()); // молодший->старший
        int[] B = reverse(b.toIntArray());
        int n = Math.max(A.length, B.length);
        List<Integer> res = new ArrayList<>();
        int carry = 0;
        for (int i = 0; i < n; i++) {
            int da = i < A.length ? A[i] : 0;
            int db = i < B.length ? B[i] : 0;
            int sum = da + db + carry;
            res.add(sum % base);
            carry = sum / base;
        }
        if (carry != 0) res.add(carry);
        // Побудувати результат старший->молодший
        NumberListImpl out = new NumberListImpl(base);
        for (int i = res.size() - 1; i >= 0; i--) out.addLast(res.get(i));
        return out;
    }

    /**
     * Віднімання a - b. Якщо b > a повертається 0 (у цій реалізації).
     */
    public static NumberListImpl subtract(NumberListImpl a, NumberListImpl b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        if (a.base != b.base) throw new IllegalArgumentException("Bases must be equal");
        int base = a.base;

        int[] A = reverse(a.toIntArray()); // молодший->старший
        int[] B = reverse(b.toIntArray());
        int n = Math.max(A.length, B.length);
        int[] R = new int[n];
        int borrow = 0;
        for (int i = 0; i < n; i++) {
            int da = i < A.length ? A[i] : 0;
            int db = i < B.length ? B[i] : 0;
            int cur = da - db - borrow;
            if (cur < 0) {
                cur += base;
                borrow = 1;
            } else borrow = 0;
            R[i] = cur;
        }
        if (borrow != 0) {
            NumberListImpl zero = new NumberListImpl(base);
            zero.addLast(0);
            return zero;
        }
        int last = R.length - 1;
        while (last > 0 && R[last] == 0) last--;
        NumberListImpl out = new NumberListImpl(base);
        for (int i = last; i >= 0; i--) out.addLast(R[i]);
        return out;
    }

    /**
     * Множення a * b (шкільний алгоритм, для помірних розмірів).
     */
    public static NumberListImpl multiply(NumberListImpl a, NumberListImpl b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        if (a.base != b.base) throw new IllegalArgumentException("Bases must be equal");
        int base = a.base;

        int[] A = reverse(a.toIntArray()); // молодший->старший
        int[] B = reverse(b.toIntArray());
        int n = A.length, m = B.length;
        int[] R = new int[n + m];
        for (int i = 0; i < n; i++) {
            int carry = 0;
            for (int j = 0; j < m; j++) {
                int cur = R[i + j] + A[i] * B[j] + carry;
                R[i + j] = cur % base;
                carry = cur / base;
            }
            int idx = i + m;
            while (carry > 0) {
                int cur = R[idx] + carry;
                R[idx] = cur % base;
                carry = cur / base;
                idx++;
            }
        }
        int last = R.length - 1;
        while (last > 0 && R[last] == 0) last--;
        NumberListImpl out = new NumberListImpl(base);
        for (int i = last; i >= 0; i--) out.addLast(R[i]);
        return out;
    }

    /**
     * Ціла частина ділення a / b. Якщо b == 0 — кинути IllegalArgumentException.
     */
    public static NumberListImpl div(NumberListImpl a, NumberListImpl b) {
        Objects.requireNonNull(a);
        Objects.requireNonNull(b);
        if (a.base != b.base) throw new IllegalArgumentException("Bases must be equal");
        int base = a.base;
        // Якщо b==0
        if (isZero(b)) throw new IllegalArgumentException("Division by zero");

        // Використаємо перетворення у великі цілочисельні операції через масиви (алгоритм ділення довгим поділом)
        // Робимо у базі `base`.
        List<Integer> dividend = toDigitsList(a); // старший->молодший
        List<Integer> divisor = toDigitsList(b);
        // Видаляємо ведучі нулі
        while (dividend.size() > 1 && dividend.get(0) == 0) dividend.remove(0);
        while (divisor.size() > 1 && divisor.get(0) == 0) divisor.remove(0);

        NumberListImpl quotient = new NumberListImpl(base);
        // Якщо dividend < divisor => 0
        if (compareDigits(dividend, divisor) < 0) {
            quotient.addLast(0);
            return quotient;
        }

        List<Integer> current = new ArrayList<>();
        for (int d : dividend) {
            current.add(d);
            // strip leading zeros
            while (current.size() > 1 && current.get(0) == 0) current.remove(0);
            int qdigit = 0;
            // знайдемо максимальний qdigit з 0..base-1 що divisor * qdigit <= current
            int low = 0, high = base - 1;
            while (low <= high) {
                int mid = (low + high) >>> 1;
                List<Integer> product = multiplyDigitsBy(divisor, mid, base);
                if (compareDigits(product, current) <= 0) {
                    qdigit = mid;
                    low = mid + 1;
                } else {
                    high = mid - 1;
                }
            }
            quotient.addLast(qdigit);
            // subtract divisor * qdigit from current
            List<Integer> prod = multiplyDigitsBy(divisor, qdigit, base);
            current = subtractDigits(current, prod, base);
            if (current.isEmpty()) current.add(0);
        }
        // прибрати ведучі нулі з частки
        List<Integer> qdigits = new ArrayList<>();
        for (int x : quotient.toIntArray()) qdigits.add(x);
        while (qdigits.size() > 1 && qdigits.get(0) == 0) qdigits.remove(0);
        NumberListImpl out = new NumberListImpl(base);
        for (int d : qdigits) out.addLast(d);
        return out;
    }

    /**
     * Залишок від ділення a % b.
     */
    public static NumberListImpl mod(NumberListImpl a, NumberListImpl b) {
        NumberListImpl q = div(a, b);
        NumberListImpl prod = multiply(q, b);
        NumberListImpl r = subtract(a, prod);
        return r;
    }

    // ---------- Логічні операції (через двійкову форму) ----------
    /**
     * Побітова AND: перетворимо обидва числа у двійкову форму (changeScale(2)),
     * виконаємо побітову операцію (вирівняємо довжину), потім повернемо результат у базу a.base.
     */
    public static NumberListImpl and(NumberListImpl a, NumberListImpl b) {
        NumberListImpl a2 = a.changeScale(2);
        NumberListImpl b2 = b.changeScale(2);
        int[] A = a2.toIntArray(); // старший->молодший
        int[] B = b2.toIntArray();
        // вирівняти довжину
        int la = A.length, lb = B.length;
        int L = Math.max(la, lb);
        NumberListImpl Aleft = padLeft(A, L, 0, 2);
        NumberListImpl Bleft = padLeft(B, L, 0, 2);
        int[] AA = Aleft.toIntArray();
        int[] BB = Bleft.toIntArray();
        NumberListImpl res2 = new NumberListImpl(2);
        for (int i = 0; i < L; i++) {
            int bit = (AA[i] & BB[i]);
            res2.addLast(bit);
        }
        return res2.changeScale(a.getBase());
    }

    /**
     * Побітова OR — аналогічно.
     */
    public static NumberListImpl or(NumberListImpl a, NumberListImpl b) {
        NumberListImpl a2 = a.changeScale(2);
        NumberListImpl b2 = b.changeScale(2);
        int[] A = a2.toIntArray(); // старший->молодший
        int[] B = b2.toIntArray();
        int la = A.length, lb = B.length;
        int L = Math.max(la, lb);
        NumberListImpl Aleft = padLeft(A, L, 0, 2);
        NumberListImpl Bleft = padLeft(B, L, 0, 2);
        int[] AA = Aleft.toIntArray();
        int[] BB = Bleft.toIntArray();
        NumberListImpl res2 = new NumberListImpl(2);
        for (int i = 0; i < L; i++) {
            int bit = (AA[i] | BB[i]);
            res2.addLast(bit);
        }
        return res2.changeScale(a.getBase());
    }

    // ---------- Допоміжні статичні методи для роботи з "цифровими" списками ----------
    // Повернути true, якщо список == 0
    private static boolean isZero(NumberListImpl a) {
        if (a == null) return true;
        if (a.isEmpty()) return true;
        // якщо є один нуль або всі цифри 0
        for (int d : a.toIntArray()) if (d != 0) return false;
        return true;
    }

    // Перетворити NumberListImpl у List<Integer> старший->молодший
    private static List<Integer> toDigitsList(NumberListImpl a) {
        List<Integer> out = new ArrayList<>();
        for (int d : a.toIntArray()) out.add(d);
        return out;
    }

    // Порівняти два масиви цифр (старший->молодший): повертає -1,0,1
    private static int compareDigits(List<Integer> A, List<Integer> B) {
        // обрізати ведучі нулі
        while (A.size() > 1 && A.get(0) == 0) A.remove(0);
        while (B.size() > 1 && B.get(0) == 0) B.remove(0);
        if (A.size() != B.size()) return Integer.compare(A.size(), B.size());
        for (int i = 0; i < A.size(); i++) {
            if (!A.get(i).equals(B.get(i))) return Integer.compare(A.get(i), B.get(i));
        }
        return 0;
    }

    // Помножити масив цифр (старший->молодший) на однозначний множник (0 <= m < base)
    private static List<Integer> multiplyDigitsBy(List<Integer> digits, int m, int base) {
        if (m == 0) {
            List<Integer> z = new ArrayList<>();
            z.add(0);
            return z;
        }
        int n = digits.size();
        List<Integer> rev = new ArrayList<>();
        for (int i = n - 1; i >= 0; i--) rev.add(digits.get(i)); // молодший->старший
        int carry = 0;
        int[] res = new int[rev.size() + 5];
        for (int i = 0; i < rev.size(); i++) {
            int cur = rev.get(i) * m + carry;
            res[i] = cur % base;
            carry = cur / base;
        }
        int idx = rev.size();
        while (carry > 0) {
            res[idx++] = carry % base;
            carry /= base;
        }
        int last = idx - 1;
        while (last > 0 && res[last] == 0) last--;
        List<Integer> out = new ArrayList<>();
        for (int i = last; i >= 0; i--) out.add(res[i]);
        return out;
    }

    // Відняти дві "digit lists" (старший->молодший), припускаючи A >= B
    private static List<Integer> subtractDigits(List<Integer> A, List<Integer> B, int base) {
        // перетворимо у молодший->старший
        int n = Math.max(A.size(), B.size());
        int[] aRev = new int[n];
        int[] bRev = new int[n];
        for (int i = 0; i < n; i++) {
            int ai = (i < A.size() ? A.get(A.size() - 1 - i) : 0);
            int bi = (i < B.size() ? B.get(B.size() - 1 - i) : 0);
            aRev[i] = ai;
            bRev[i] = bi;
        }
        int borrow = 0;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            int cur = aRev[i] - bRev[i] - borrow;
            if (cur < 0) { cur += base; borrow = 1; } else borrow = 0;
            res[i] = cur;
        }
        // побудувати старший->молодший
        int last = n - 1;
        while (last > 0 && res[last] == 0) last--;
        List<Integer> out = new ArrayList<>();
        for (int i = last; i >= 0; i--) out.add(res[i]);
        if (out.isEmpty()) out.add(0);
        return out;
    }

    // Помножити digits (старший->молодший) на цифру, повернути як NumberListImpl
    private static NumberListImpl digitsToNumber(List<Integer> digits, int base) {
        NumberListImpl out = new NumberListImpl(base);
        for (int d : digits) out.addLast(d);
        return out;
    }

    // Помножити масив digits на m і повернути як NumberListImpl
    private static NumberListImpl multiplyDigitsByToNumber(List<Integer> digits, int m, int base) {
        return digitsToNumber(multiplyDigitsBy(digits, m, base), base);
    }

    // Паддінг ліворуч (додати ведучі нулі) для масиву int старший->молодший
    private static NumberListImpl padLeft(int[] arr, int L, int pad, int b) {
        NumberListImpl out = new NumberListImpl(b);
        int diff = L - arr.length;
        for (int i = 0; i < diff; i++) out.addLast(pad);
        for (int v : arr) out.addLast(v);
        return out;
    }

    // Повернути масив у зворотньому порядку
    private static int[] reverse(int[] arr) {
        int[] r = new int[arr.length];
        for (int i = 0; i < arr.length; i++) r[i] = arr[arr.length - 1 - i];
        return r;
    }

    // ---------- Допоміжні перетворювачі ----------
    // Порівняти два списки-цифр (масиви старший->молодший)
    private static int compareDigits(int[] A, int[] B) {
        int i = 0;
        while (i < A.length && i < B.length && A[i] == B[i]) i++;
        if (A.length != B.length) return Integer.compare(A.length, B.length);
        for (int j = 0; j < A.length; j++) if (A[j] != B[j]) return Integer.compare(A[j], B[j]);
        return 0;
    }
}

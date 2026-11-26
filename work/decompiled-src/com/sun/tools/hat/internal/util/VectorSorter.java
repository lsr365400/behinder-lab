/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package com.sun.tools.hat.internal.util;

import com.sun.tools.hat.internal.util.Comparer;
import java.util.Vector;

public class VectorSorter {
    public static void sort(Vector<Object> vector, Comparer comparer) {
        VectorSorter.quickSort(vector, comparer, 0, vector.size() - 1);
    }

    public static void sortVectorOfStrings(Vector<Object> vector) {
        VectorSorter.sort(vector, new Comparer(){

            @Override
            public int compare(Object object, Object object2) {
                return ((String)object).compareTo((String)object2);
            }
        });
    }

    private static void swap(Vector<Object> vector, int n, int n2) {
        Object object = vector.elementAt(n);
        vector.setElementAt(vector.elementAt(n2), n);
        vector.setElementAt(object, n2);
    }

    private static void quickSort(Vector<Object> vector, Comparer comparer, int n, int n2) {
        if (n2 <= n) {
            return;
        }
        int n3 = (n + n2) / 2;
        if (n3 != n) {
            VectorSorter.swap(vector, n3, n);
        }
        Object object = vector.elementAt(n);
        int n4 = n - 1;
        int n5 = n + 1;
        int n6 = n2;
        while (n5 <= n6) {
            int n7;
            int n8 = comparer.compare(vector.elementAt(n5), object);
            if (n8 <= 0) {
                if (n8 < 0) {
                    n4 = n5;
                }
                ++n5;
                continue;
            }
            while ((n7 = comparer.compare(vector.elementAt(n6), object)) > 0 && n5 <= --n6) {
            }
            if (n5 > n6) continue;
            VectorSorter.swap(vector, n5, n6);
            if (n7 < 0) {
                n4 = n5;
            }
            ++n5;
            --n6;
        }
        if (n4 > n) {
            VectorSorter.swap(vector, n, n4);
            VectorSorter.quickSort(vector, comparer, n, n4 - 1);
        }
        VectorSorter.quickSort(vector, comparer, n6 + 1, n2);
    }
}


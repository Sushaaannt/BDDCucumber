package javaDoc.allCommonMethodsForPractice;

import org.testng.annotations.Test;

import java.util.*;

public class commonMethods {
    @Test
    public void listInterface(){
        ArrayList<Integer> al = new ArrayList<>(5);
        al.add(111);
        al.add(3334);
        al.add(342);
        al.add(675);
        al.add(445);
        al.add(688);
        System.out.println(al.size());
        for(Integer al1:al){
            System.out.print(al1+ " ");
        }
        System.out.println("\n========Remove==========");
        al.remove(0);
        for(Integer al1:al){
            System.out.print(al1+ " ");
        }
        System.out.println("\n=========Replace/update=========");
        al.set(3,787);
        int i =al.set(4,555);
        for(Integer al1:al){
            System.out.print(al1+ " ");
        }
        System.out.println("Replaced integer at 4th place is "+ i);

        System.out.println("=========addAll========");
        ArrayList<Integer> arr = new ArrayList<>();
        arr.add(100);
        arr.add(200);
        arr.add(300);
        al.addAll(arr);
        System.out.print(al);
        System.out.println("\n=========sorting========");
        Collections.sort(al);
        System.out.println(al);
    }
    @Test
    public void hashsetmethod()
    {
        // Creating an empty HashSet
        HashSet<String> h = new HashSet<>();

        // Adding elements into HashSet
        // using add() method
        h.add("UK");
        h.add("India");
        h.add("Australia");
        h.add("South Africa");

        // Adding duplicate elements
        h.add("India");

        // Displaying the HashSet
        System.out.println(h);
        System.out.println("List contains India or not:"
                + h.contains("India"));

        // Removing items from HashSet
        // using remove() method
        h.remove("Australia");
        System.out.println("List after removing Australia:"
                + h);

        // Display message
        System.out.println("Iterating over list:");

        // Iterating over hashSet items
        Iterator<String> i = h.iterator();

        // Holds true till there is single element remaining
        while (i.hasNext())

            // Iterating over elements
            // using next() method
            System.out.println(i.next());
        //for (String s : h) System.out.println(s);
        //========================================
        HashSet cloned_set = new HashSet();

        // Cloning the set using clone() method
        cloned_set = (HashSet)h.clone();
        //HashSet cloned_set = (HashSet) h.clone();

        // Displaying the new Set after Cloning;
        System.out.println("The new set: " + cloned_set);
    }
    public static void main(String[] args) {
        middleElement();       //  easyMoveZerosToEnd();

    }
    public static void moveZerosToStart() {
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(0, 2, 0, 4, 5, 0, 3, 0, 1,0,0));
        System.out.println("Original List: " + list);

        int last = list.size() - 1;

        // Single loop, handles both shifting and zero-filling
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i) != 0) {
                list.set(last, list.get(i));
                if (last != i) {
                    list.set(i, 0); // fill zero if we moved a number
                }
                last--;
            }
        }
        System.out.println("Zeros Moved to Start: " + list);
    }
    public static void moveZerosToEnd() {
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(0, 2, 0, 4, 5, 0, 3, 0, 1, 0, 0));
        System.out.println("Original List: " + list);

        int first = 0; // Start from beginning to shift non-zeros to the front

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) != 0) {
                list.set(first, list.get(i));
                if (first != i) {
                    list.set(i, 0); // Fill 0 where value was moved from
                }
                first++;
            }
        }
        System.out.println("Zeros Moved to End: " + list);
    }
    public static void easyMoveZerosToStart() {
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(0, 2, 0, 4, 5, 0, 3, 0, 1, 0, 0));
        System.out.println("Original List: " + list);
        ArrayList<Integer> result = new ArrayList<>();

        // Step 1: Add all zeros first
        for (int num : list) {
            if (num == 0) {
                result.add(0);
            }
        }
        // Step 2: Add all non-zero numbers
        for (int num : list) {
            if (num != 0) {
                result.add(num);
            }
        }
        // Step 3: Copy result back to original list
        for (int i = 0; i < list.size(); i++) {
            list.set(i, result.get(i));
        }
        System.out.println("Zeros Moved to Start: " + list);
    }
    public static void easyMoveZerosToEnd() {
        ArrayList<Integer> list = new ArrayList<>(Arrays.asList(0, 2, 0, 4, 5, 0, 3, 0, 1, 0, 0));
        System.out.println("Original List: " + list);

        ArrayList<Integer> result = new ArrayList<>();
        // Step 1: Add all non-zero numbers first
        for (int num : list) {
            if (num != 0) {
                result.add(num);
            }
        }
        // Step 2: Add all zeros after that
        for (int num : list) {
            if (num == 0) {
                result.add(0);
            }
        }
        // Step 3: Copy result back to original list
        for (int i = 0; i < list.size(); i++) {
            list.set(i, result.get(i));
        }
        System.out.println("Zeros Moved to End: " + list);
    }
    public static void mergeSortedArrays() {
        int[] a = {1, 3, 5, 7};
        int[] b = {2, 4, 6, 8, 10};

        int[] merged = new int[a.length + b.length];

        int i = 0, j = 0, k = 0;

        while (i < a.length && j < b.length) {
            if (a[i] < b[j]) {
                merged[k++] = a[i++];
            } else {
                merged[k++] = b[j++];
            }
        }

        while (i < a.length) {
            merged[k++] = a[i++];
        }

        while (j < b.length) {
            merged[k++] = b[j++];
        }

        System.out.println(Arrays.toString(merged));
    }
    public static void middleElement() {
        LinkedList<Integer> list = new LinkedList<>();
        // Add elements
        list.add(10);
        list.add(20);
        list.add(30);
        list.add(40);
        list.add(50);

        // Find middle
        int middleIndex = list.size() / 2;
        System.out.println("Middle Element: " + list.get(middleIndex));
    }
    @Test
    public static void longestCommonPrefix() {
        String[] stars = {"flower", "flow", "floght","Florida"};

        String prefix = stars[0]; // Start with the first string as base

        for (int i = 1; i < stars.length; i++) {
            // Reduce the prefix until the current string starts with it
            while (!stars[i].startsWith(prefix)) {
                prefix = prefix.substring(0, prefix.length() - 1);
                System.out.println("Longest Common Prefix: " + prefix);
                // If nothing is common
                if (prefix.isEmpty()){
                    System.out.println("Empty Prefix: " + "");
                    return;
                }
            }
        }

        System.out.println("Longest Common Prefix: " + prefix);
    }
}

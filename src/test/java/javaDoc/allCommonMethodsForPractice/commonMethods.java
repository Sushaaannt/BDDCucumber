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
        String a="sushant Bodke";
        String b= String.valueOf(a.charAt(6))+String.valueOf(a.charAt(8));
        a=a.replace(" ","");
        a=a.replace("B","");
        System.out.print(a+b);



//        String []b =a.split("");
//       for (int i =0 ; i<a.length();i++){
//           System.out.print(a.charAt(i));
//           if (b[i].equalsIgnoreCase("t")||b[i].equalsIgnoreCase("B")||){
//               a.replace("t","");
//
//           }
//       }
    }
}

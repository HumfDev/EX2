import java.lang.reflect.Array;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

public class BinaryMaxHeap <T extends Comparable<T>> implements MyPriorityQueue<T> {
    private int size; // Maintains the size of the data structure
    private T[] arr; // The array containing all items in the data structure
                     // index 0 must be utilized
    private Map<T, Integer> itemToIndex; // Keeps track of which index of arr holds each item.

    public BinaryMaxHeap(){
        // Th is line just creates an array of type T. We're doing it this way just
        // because of weird java generics stuff (that I frankly don't totally understand)
        // If you want to create a new array anywhere else (e.g. to resize) then
        // You should mimic this line. The second argument is the size of the new array.
        arr = (T[]) Array.newInstance(Comparable.class, 10);
        size = 0;
        itemToIndex = new HashMap<>();
    }

    // move the item at index i "rootward" until
    // the heap property holds
    private void percolateUp(int i){
        while (i > 0 && arr[i].compareTo(arr[(i-1)/2]) > 0){
            int parent = (i-1)/2;
            T temp = arr[i];
            arr[i] = arr[parent];
            arr[parent] = temp;
            itemToIndex.put(arr[i], i);
            itemToIndex.put(arr[parent], parent);
            i = parent;
        }
    }

    // move the item at index i "leafward" until
    // the heap property holds
    private void percolateDown(int i){
        boolean swapped = true;
        while (2*i+1 < size && swapped){
            swapped = false;
            int maxChild = 2*i+1;
            if (2*i+2 < size && arr[2*i+2].compareTo(arr[2*i+1]) > 0) maxChild = 2*i+2;
            if (arr[i].compareTo(arr[maxChild]) < 0){
                T temp = arr[i];
                arr[i] = arr[maxChild];
                arr[maxChild] = temp;
                itemToIndex.put(arr[i], i);
                itemToIndex.put(arr[maxChild], maxChild);
                i = maxChild;
                swapped = true;
            }
        }
    }

    // copy all items into a larger array to make more room.
    private void resize(){
        T[] larger = (T[]) Array.newInstance(Comparable.class, arr.length*2);
        for(int i = 0; i < arr.length; i++){
            larger[i] = arr[i];
        }
        arr = larger;
    }

    public void insert(T item){
        if (size == arr.length){
            resize();
        }
        arr[size] = item;
        itemToIndex.put(item, size);
        percolateUp(size);
        size++;
    }

    public T extract(){
        if (isEmpty()){
            throw new IllegalStateException("Cannot extract from an empty priority queue!");
        }
        T max = arr[0];
        itemToIndex.remove(max);
        size--;
        if (size > 0){
            arr[0] = arr[size];
            arr[size] = null;
            itemToIndex.put(arr[0], 0);
            percolateDown(0);
        } else {
            arr[0] = null;
        }
        return max;
    }

    // Remove the item at the given index.
    // Make sure to maintain the heap property!
    private T remove(int index){
        T removed = arr[index];
        itemToIndex.remove(removed);
        size--;
        if (index < size){
            arr[index] = arr[size];
            arr[size] = null;
            itemToIndex.put(arr[index], index);
            updatePriority(index);
        } else {
            arr[index] = null;
        }
        return removed;
    }

    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public void remove(T item){
        if (!itemToIndex.containsKey(item)){
            throw new IllegalArgumentException();
        }
        remove(itemToIndex.get(item));
    }

    // Determine whether to percolate up/down
    // the item at the given index, then do it!
    private void updatePriority(int index){
        if (index > 0 && arr[index].compareTo(arr[(index-1)/2]) > 0){
            percolateUp(index);
        } else {
            percolateDown(index);
        }
    }

    // This method gets called after the client has
    // changed an item in a way that may change its
    // priority. In this case, the client should call
    // updatePriority on that changed item so that
    // the heap can restore the heap property.
    // Throws an IllegalArgumentException if the given
    // item is not an element of the priority queue.
    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public void updatePriority(T item){
	    if(!itemToIndex.containsKey(item)){
            throw new IllegalArgumentException("Given item is not present in the priority queue!");
	    }
        updatePriority(itemToIndex.get(item));
    }

    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public boolean isEmpty(){
        return size == 0;
    }

    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public int size(){
        return size;
    }

    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public T peek(){
        if(isEmpty()){
            throw new IllegalStateException();
        }
        return arr[0];
    }

    // We have provided a recommended implementation
    // You're welcome to do something different, though!
    public List<T> toList(){
        List<T> copy = new ArrayList<>();
        for(int i = 0; i < size; i++){
            copy.add(i, arr[i]);
        }
        return copy;
    }

    // For debugging
    public String toString(){
        if(size == 0){
            return "[]";
        }
        String str = "[(" + arr[0] + " " + itemToIndex.get(arr[0]) + ")";
        for(int i = 1; i < size; i++ ){
            str += ",(" + arr[i] + " " + itemToIndex.get(arr[i]) + ")";
        }
        return str + "]";
    }
}

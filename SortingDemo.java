import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

// 1. Интерфейс для алгоритмов сортировки
interface SortAlgorithm {
    /**
     * Сортирует массив в порядке возрастания
     * @param array массив для сортировки
     * @param <T> тип элементов, должен быть Comparable
     */
    <T extends Comparable<T>> void sort(T[] array);
    
    /**
     * Сортирует массив с использованием компаратора
     * @param array массив для сортировки
     * @param comparator компаратор для сравнения элементов
     * @param <T> тип элементов
     */
    <T> void sort(T[] array, Comparator<T> comparator);
}

// 2. Быстрая сортировка (QuickSort)
class QuickSort implements SortAlgorithm {
    
    @Override
    public <T extends Comparable<T>> void sort(T[] array) {
        quickSort(array, 0, array.length - 1, null);
    }
    
    @Override
    public <T> void sort(T[] array, Comparator<T> comparator) {
        quickSort(array, 0, array.length - 1, comparator);
    }
    
    private <T> void quickSort(T[] array, int low, int high, Comparator<T> comparator) {
        if (low < high) {
            int pivotIndex = partition(array, low, high, comparator);
            quickSort(array, low, pivotIndex - 1, comparator);
            quickSort(array, pivotIndex + 1, high, comparator);
        }
    }
    
    private <T> int partition(T[] array, int low, int high, Comparator<T> comparator) {
        // Выбираем опорный элемент (медиана трех)
        T pivot = medianOfThree(array, low, high);
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            if (compare(array[j], pivot, comparator) <= 0) {
                i++;
                swap(array, i, j);
            }
        }
        swap(array, i + 1, high);
        return i + 1;
    }
    
    private <T> T medianOfThree(T[] array, int low, int high) {
        int mid = low + (high - low) / 2;
        
        // Сортируем low, mid, high
        if (compare(array[low], array[mid], null) > 0) {
            swap(array, low, mid);
        }
        if (compare(array[low], array[high], null) > 0) {
            swap(array, low, high);
        }
        if (compare(array[mid], array[high], null) > 0) {
            swap(array, mid, high);
        }
        
        // Помещаем медиану в конец
        swap(array, mid, high);
        return array[high];
    }
    
    @SuppressWarnings("unchecked")
    private <T> int compare(T a, T b, Comparator<T> comparator) {
        if (comparator != null) {
            return comparator.compare(a, b);
        } else {
            return ((Comparable<T>) a).compareTo(b);
        }
    }
    
    private <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}

// 3. Сортировка слиянием (MergeSort)
class MergeSort implements SortAlgorithm {
    
    @Override
    public <T extends Comparable<T>> void sort(T[] array) {
        mergeSort(array, 0, array.length - 1, null);
    }
    
    @Override
    public <T> void sort(T[] array, Comparator<T> comparator) {
        mergeSort(array, 0, array.length - 1, comparator);
    }
    
    private <T> void mergeSort(T[] array, int left, int right, Comparator<T> comparator) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            
            mergeSort(array, left, mid, comparator);
            mergeSort(array, mid + 1, right, comparator);
            merge(array, left, mid, right, comparator);
        }
    }
    
    @SuppressWarnings("unchecked")
    private <T> void merge(T[] array, int left, int mid, int right, Comparator<T> comparator) {
        // Создаем временные массивы
        Object[] leftArray = Arrays.copyOfRange(array, left, mid + 1);
        Object[] rightArray = Arrays.copyOfRange(array, mid + 1, right + 1);
        
        int i = 0, j = 0, k = left;
        
        // Сливаем временные массивы обратно в основной
        while (i < leftArray.length && j < rightArray.length) {
            if (compare((T) leftArray[i], (T) rightArray[j], comparator) <= 0) {
                array[k++] = (T) leftArray[i++];
            } else {
                array[k++] = (T) rightArray[j++];
            }
        }
        
        // Копируем оставшиеся элементы
        while (i < leftArray.length) {
            array[k++] = (T) leftArray[i++];
        }
        
        while (j < rightArray.length) {
            array[k++] = (T) rightArray[j++];
        }
    }
    
    @SuppressWarnings("unchecked")
    private <T> int compare(T a, T b, Comparator<T> comparator) {
        if (comparator != null) {
            return comparator.compare(a, b);
        } else {
            return ((Comparable<T>) a).compareTo(b);
        }
    }
}

// 4. Пирамидальная сортировка (HeapSort)
class HeapSort implements SortAlgorithm {
    
    @Override
    public <T extends Comparable<T>> void sort(T[] array) {
        heapSort(array, null);
    }
    
    @Override
    public <T> void sort(T[] array, Comparator<T> comparator) {
        heapSort(array, comparator);
    }
    
    private <T> void heapSort(T[] array, Comparator<T> comparator) {
        int n = array.length;
        
        // Построение max-heap
        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(array, n, i, comparator);
        }
        
        // Извлекаем элементы из кучи один за другим
        for (int i = n - 1; i > 0; i--) {
            // Перемещаем текущий корень в конец
            swap(array, 0, i);
            
            // Вызываем heapify на уменьшенной куче
            heapify(array, i, 0, comparator);
        }
    }
    
    private <T> void heapify(T[] array, int n, int i, Comparator<T> comparator) {
        int largest = i; // Инициализируем наибольший элемент как корень
        int left = 2 * i + 1;
        int right = 2 * i + 2;
        
        // Если левый дочерний элемент больше корня
        if (left < n && compare(array[left], array[largest], comparator) > 0) {
            largest = left;
        }
        
        // Если правый дочерний элемент больше, чем самый большой элемент на данный момент
        if (right < n && compare(array[right], array[largest], comparator) > 0) {
            largest = right;
        }
        
        // Если самый большой элемент не корень
        if (largest != i) {
            swap(array, i, largest);
            
            // Рекурсивно преобразуем в двоичную кучу затронутое поддерево
            heapify(array, n, largest, comparator);
        }
    }
    
    @SuppressWarnings("unchecked")
    private <T> int compare(T a, T b, Comparator<T> comparator) {
        if (comparator != null) {
            return comparator.compare(a, b);
        } else {
            return ((Comparable<T>) a).compareTo(b);
        }
    }
    
    private <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}

// 5. Вспомогательный класс для тестирования и утилит
class SortingUtils {
    
    /**
     * Проверяет, отсортирован ли массив
     */
    public static <T extends Comparable<T>> boolean isSorted(T[] array) {
        for (int i = 0; i < array.length - 1; i++) {
            if (array[i].compareTo(array[i + 1]) > 0) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Проверяет, отсортирован ли массив с использованием компаратора
     */
    public static <T> boolean isSorted(T[] array, Comparator<T> comparator) {
        for (int i = 0; i < array.length - 1; i++) {
            if (comparator.compare(array[i], array[i + 1]) > 0) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Создает массив случайных целых чисел
     */
    public static Integer[] generateRandomArray(int size, int min, int max) {
        Integer[] array = new Integer[size];
        Random random = ThreadLocalRandom.current();
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(max - min + 1) + min;
        }
        return array;
    }
    
    /**
     * Создает отсортированный массив
     */
    public static Integer[] generateSortedArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = i;
        }
        return array;
    }
    
    /**
     * Создает обратно отсортированный массив
     */
    public static Integer[] generateReverseSortedArray(int size) {
        Integer[] array = new Integer[size];
        for (int i = 0; i < size; i++) {
            array[i] = size - i - 1;
        }
        return array;
    }
    
    /**
     * Копирует массив
     */
    public static <T> T[] copyArray(T[] original) {
        return Arrays.copyOf(original, original.length);
    }
    
    /**
     * Выводит массив на экран
     */
    public static <T> void printArray(T[] array) {
        System.out.println(Arrays.toString(array));
    }
}

// 6. Демонстрация работы
public class SortingDemo {
    public static void main(String[] args) {
        System.out.println("=== Демонстрация алгоритмов сортировки ===");
        
        demoQuickSort();
        demoMergeSort();
        demoHeapSort();
        
        System.out.println("\n=== Сравнение производительности ===");
        comparePerformance();
        
        System.out.println("\n=== Сортировка с компаратором ===");
        demoWithComparator();
    }
    
    private static void demoQuickSort() {
        System.out.println("\n--- Быстрая сортировка (QuickSort) ---");
        
        Integer[] array = {64, 34, 25, 12, 22, 11, 90, 5, 77, 30};
        System.out.println("Исходный массив: " + Arrays.toString(array));
        
        SortAlgorithm sorter = new QuickSort();
        sorter.sort(array);
        
        System.out.println("Отсортированный массив: " + Arrays.toString(array));
        System.out.println("Проверка сортировки: " + SortingUtils.isSorted(array));
    }
    
    private static void demoMergeSort() {
        System.out.println("\n--- Сортировка слиянием (MergeSort) ---");
        
        String[] array = {"banana", "apple", "cherry", "date", "fig", "elderberry"};
        System.out.println("Исходный массив: " + Arrays.toString(array));
        
        SortAlgorithm sorter = new MergeSort();
        sorter.sort(array);
        
        System.out.println("Отсортированный массив: " + Arrays.toString(array));
        System.out.println("Проверка сортировки: " + SortingUtils.isSorted(array));
    }
    
    private static void demoHeapSort() {
        System.out.println("\n--- Пирамидальная сортировка (HeapSort) ---");
        
        Double[] array = {3.14, 2.71, 1.41, 1.61, 0.57, 2.35, 4.66, 1.73};
        System.out.println("Исходный массив: " + Arrays.toString(array));
        
        SortAlgorithm sorter = new HeapSort();
        sorter.sort(array);
        
        System.out.println("Отсортированный массив: " + Arrays.toString(array));
        System.out.println("Проверка сортировки: " + SortingUtils.isSorted(array));
    }
    
    private static void comparePerformance() {
        final int ARRAY_SIZE = 10000;
        
        System.out.println("Тестирование на массиве из " + ARRAY_SIZE + " элементов:");
        
        // Генерируем тестовые данные
        Integer[] randomArray = SortingUtils.generateRandomArray(ARRAY_SIZE, 0, 10000);
        Integer[] sortedArray = SortingUtils.generateSortedArray(ARRAY_SIZE);
        Integer[] reverseArray = SortingUtils.generateReverseSortedArray(ARRAY_SIZE);
        
        // Тестируем на случайном массиве
        testAlgorithm("QuickSort (случайный)", new QuickSort(), SortingUtils.copyArray(randomArray));
        testAlgorithm("MergeSort (случайный)", new MergeSort(), SortingUtils.copyArray(randomArray));
        testAlgorithm("HeapSort  (случайный)", new HeapSort(), SortingUtils.copyArray(randomArray));
        
        // Тестируем на отсортированном массиве
        testAlgorithm("QuickSort (отсортированный)", new QuickSort(), SortingUtils.copyArray(sortedArray));
        testAlgorithm("MergeSort (отсортированный)", new MergeSort(), SortingUtils.copyArray(sortedArray));
        testAlgorithm("HeapSort  (отсортированный)", new HeapSort(), SortingUtils.copyArray(sortedArray));
        
        // Тестируем на обратно отсортированном массиве
        testAlgorithm("QuickSort (обратный)", new QuickSort(), SortingUtils.copyArray(reverseArray));
        testAlgorithm("MergeSort (обратный)", new MergeSort(), SortingUtils.copyArray(reverseArray));
        testAlgorithm("HeapSort  (обратный)", new HeapSort(), SortingUtils.copyArray(reverseArray));
    }
    
    private static void demoWithComparator() {
        System.out.println("Сортировка объектов с использованием компаратора:");
        
        class Person {
            String name;
            int age;
            
            Person(String name, int age) {
                this.name = name;
                this.age = age;
            }
            
            @Override
            public String toString() {
                return name + "(" + age + ")";
            }
        }
        
        Person[] people = {
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 20),
            new Person("Diana", 35),
            new Person("Eve", 28)
        };
        
        System.out.println("Исходный массив: " + Arrays.toString(people));
        
        // Сортировка по возрасту
        SortAlgorithm sorter = new QuickSort();
        sorter.sort(people, Comparator.comparingInt(p -> p.age));
        
        System.out.println("Отсортировано по возрасту: " + Arrays.toString(people));
        
        // Сортировка по имени
        sorter.sort(people, Comparator.comparing(p -> p.name));
        
        System.out.println("Отсортировано по имени: " + Arrays.toString(people));
    }
    
    private static <T extends Comparable<T>> void testAlgorithm(String name, SortAlgorithm algorithm, T[] array) {
        long startTime = System.nanoTime();
        algorithm.sort(array);
        long endTime = System.nanoTime();
        
        double duration = (endTime - startTime) / 1_000_000.0; // в миллисекундах
        boolean sorted = SortingUtils.isSorted(array);
        
        System.out.printf("%-25s: %.3f ms, отсортирован: %s\n", name, duration, sorted);
    }
}
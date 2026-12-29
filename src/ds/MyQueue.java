package ds;

/**
 * 循环队列（基于动态数组）。front 指向队首元素，rear 指向下一个入队位置。
 * 队列满时自动扩容，通过取模实现头尾游标的循环移动。
 */
public class MyQueue {
    private static final int INITIAL_CAPACITY = 16;
    private Object[] data;
    private int front;
    private int rear;
    private int size;

    public MyQueue() {
        data = new Object[INITIAL_CAPACITY];
        front = 0;
        rear = 0;
        size = 0;
    }

    /**
     * 入队，将元素加入队尾
     * @param value 入队的元素
     */
    public void offer(Object value) {
        if (size == data.length) {
            grow();
        }
        data[rear] = value;
        rear = (rear + 1) % data.length;
        size++;
    }

    /**
     * 出队，移除并返回队首元素
     * @return 队首元素，若队列为空返回null
     */
    public Object poll() {
        if (size == 0) {
            return null;
        }
        Object value = data[front];
        data[front] = null;
        front = (front + 1) % data.length;
        size--;
        return value;
    }

    /**
     * 判断队列是否为空
     * @return 若队列为空返回true，否则返回false
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /** @return 队列当前元素数量 */
    public int size() {
        return size;
    }

    private void grow() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[(front + i) % data.length];
        }
        data = newData;
        front = 0;
        rear = size;
    }
}

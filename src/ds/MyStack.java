package ds;

public class MyStack {
    private static class Node {
        int[] value;
        Node next;
        Node(int[] is) { this.value = is; }
    }
    private Node top;
    private int size;

    /**
     * 入栈，将元素压入栈顶
     * @param is 入栈的元素
     */
    public void push(int[] is) {
        Node node = new Node(is);
        node.next = top;
        top = node;
        size++;
    }

    /**
     * 出栈，移除并返回栈顶元素
     * @return 栈顶元素，若栈为空返回null
     */
    public int[] pop() {
        if (top == null) {
            return null;
        }
        int[] value = top.value;
        top = top.next;
        size--;
        return value;
    }

    /**
     * 判断栈是否为空
     * @return 若栈为空返回true，否则返回false
     */
    public boolean isEmpty() {
        return top == null;
    }

    /** @return 栈中元素数量 */
    public int size() {
        return size;
    }
}

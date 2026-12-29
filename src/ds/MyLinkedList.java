package ds;

import java.util.Objects;

public class MyLinkedList {
    private Node head;
    private Node tail;
    private int size;

    /**
     * 在链表尾部添加一个节点
     * @param value 节点存储的值
     */
    public void add(Object value) {
        Node node = new Node(value);
        if (head == null) {
            head = node;
        } else {
            tail.next = node;
        }
        tail = node;
        size++;
    }

    /**
     * 删除链表中第一个等于value的节点
     * @param value 要删除的值
     * @return 是否删除成功
     */
    public boolean remove(Object value) {
        Node prev = null;
        Node cur = head;
        while (cur != null) {
            if (Objects.equals(cur.value, value)) {
                if (prev == null) {
                    head = cur.next;
                } else {
                    prev.next = cur.next;
                }
                if (cur == tail) {
                    tail = prev;
                }
                cur.next = null;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    /**
     * 获取链表头节点
     * @return 头节点Node
     */
    public Node getHead() {
        return head;
    }

    /** @return 链表中的节点数量 */
    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public static class Node {
        public Object value;
        public Node next;
        public Node(Object value) { this.value = value; }
    }
}

package com.lunara.core.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Data
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public class Page<E> extends AbstractList<E> {
    private int totalPages;
    private long totalElements;
    private int numberOfElements;
    private int size;
    private int number;
    private List<E> content;

    public Page() {
        content = new ArrayList<>();
    }

    /**
     * 分页封装对象构造函数
     *
     * @param content  content
     * @param pageInfo pageInfo
     * @param total    total
     */
    public Page(List<E> content, PageInfo pageInfo, long total) {
        this.content = content;
        this.number = pageInfo.getPage();
        this.size = pageInfo.getSize();
        this.totalElements = total;
        this.totalPages = (size > 0 ? ((int) (total - 1) / size + 1) : 0);
        this.numberOfElements = content.size();

    }


    @Override
    public E get(int i) {
        return content.get(i);
    }

    @Override
    public int size() {
        return content.size();
    }

}

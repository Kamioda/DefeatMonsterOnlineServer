package com.kamioda.defeatmonster.logic;

import java.util.List;

import org.apache.commons.math3.random.MersenneTwister;
import org.springframework.stereotype.Component;

@Component
public class Random {

    private final MersenneTwister mt;

    public Random() {
        // 現在時刻をシードに設定
        this.mt = new MersenneTwister(System.currentTimeMillis());
    }

    public Random(long seed) {
        // 任意のシードを設定（固定したい場合は引数にlong値を渡す）
        this.mt = new MersenneTwister(seed);
    }

    /** 0.0 以上 1.0 未満の double 乱数を生成 */
    public double nextDouble() {
        return mt.nextDouble();
    }

    public <I> I select(List<I> list) {
        return list.get(nextInt(0, list.size() - 1));
    }

    /** 指定範囲の整数乱数を生成 */
    public int nextInt(int min, int max) {
        return mt.nextInt(max - min + 1) + min;
    }

    /** 真偽値乱数を生成 */
    public boolean nextBoolean() {
        return mt.nextBoolean();
    }
}

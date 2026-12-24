/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

// #1on1: enumとは？ (2026/12/24)
// 実はクラス。
// enumは2005年くらいから。Javaは1995年から。
/*
public class TradTicketType {
    public static final TradTicketType ONE_DAY = new TradTicketType(false, ...);
    public static final TradTicketType TWO_DAY = new TradTicketType(false, ...);
    ...
    private TradTicketType() { // 他の人が勝手にインスタンスを作れないようにする
    }
}

if (ticket.getTicketType() == TradTicketType.ONE_DAY) { // "==" はインスタンスの同一性(アドレス)
    ...
}

// 新しくインスタンスを作ったら判定が破綻してしまうので、作れないように工夫する必要がある
if (new TradTicketType(false, ...) == TradTicketType.ONE_DAY) { // これはできない
}
 */
// なので、enumは「インスタンス限定型クラス」みたいなもの。
// でもって、enumは「enum的クラス」を文法として簡単に書けるようにしたもの。
// ということで、やっぱりenumはクラス。であり、オブジェクト。
// なのでなので、チケット種別という概念が持つデータを定義しても何も問題ない。
//
// 他の言語のenumとかは、表現方法や扱いがちょっと違うかもだけど、
// Javaのenumをベースに比較してみると、理解しやすくなるかも。
/**
 * @author sugimoto
 */
public enum TicketType {
    ONE_DAY(false), TWO_DAY(false), FOUR_DAY(false), NIGHT_ONLY_TWO_DAY(true);

    private final boolean nightOnly;

    private TicketType(boolean nightOnly) {
        this.nightOnly = nightOnly;
    }

    public boolean isNightOnly() {
        return nightOnly;
    }
}

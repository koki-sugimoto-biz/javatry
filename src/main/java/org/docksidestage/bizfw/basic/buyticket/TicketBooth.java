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

// done sugimoto javadoc, authorの追加を全体的に見直してください by jflute (2026/12/09)
// (既存クラスだったら、authorを追加する: javatryルールとして)

// #1on1: $リリースフロー、リリース準備いっぱい、どこから確認 (2026/12/24)
// 業務的な影響、システム的な影響、連動する影響。。。
//
// 影響のカテゴライズ。
// o 業務だけの影響
// o システムだけの影響
// o 両方連動する影響 // ここも大変
//
// 全体像を把握してるかしてないか。
// 普段からどことどう連携しているのか？は把握しておきたい。
// それがわかると、自分のシステムの役割を理解しやすい。
// いったん1時間でもいいから立ち止まって全体像を把握する。
/**
 * @author jflute
 * @author sugimoto
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                          Definition
    //                                                                          ==========
    private static final int MAX_QUANTITY = 10;
    private static final int ONE_DAY_PRICE = 7400; // when 2019/06/15
    private static final int TWO_DAY_PRICE = 13200;
    private static final int FOUR_DAY_PRICE = 22400;
    private static final int NIGHT_ONLY_TWO_DAY_PRICE = 7400;

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    private int quantity = MAX_QUANTITY;
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public TicketBooth() {
    }

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    // done sugimoto javadoc, 戻り値が追加されたので @return を追加しておいてください by jflute (2026/12/09)
    // 既存のjavadocだけど、残しておくのであれば正しい状態に維持しておきたい。
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The one-day passport bought by park guest. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        // TODO sugimoto 修行++: チケットの種類が増えたときの手間をもう少し減らしたい by jflute (2026/12/09)
        // 今: PRICEの定義追加、TicketTypeの要素追加、Boothのメソッド追加でコピペ修正
        //  → 修正箇所が3箇所ある
        // 理想: 2箇所にしたい (1箇所どこか減らせれば) (Boothのメソッド追加は減らせない)
        //
        // 補足: 価格自体、チケットの種類自体の追加はどこかでは絶対必要なのでそれがなくなるわけじゃない。
        // ただ、追加箇所が飛び飛びなのをどうにかしたい。
        // あと、buyメソッドの中で、one (チケットの種類) に関する記述が減るようにしたい
        // (今: 3つのチケットの種類依存のデータを指定しているが、1つにできる: oneという言葉一回しか出てこない)
        // (コピペ修正の安全性も配慮して)
        doBuyPassport(handedMoney, ONE_DAY_PRICE);
        return new Ticket(TicketType.ONE_DAY, ONE_DAY_PRICE, 1);
    }

    // #1on1: コピペの内訳 (コピペは悪なのか？) (2026/12/09)
    // A. ロジックをコピーして、冗長にさせてしまうコピペは良くない。
    // B. 雛形として既存コードをコピーして新しいものを作るためのコピペはやらざるを得ない!?
    //    (事務作業効率のためのコピペ)
    // ただし、AとBの線引が曖昧になりがち。
    // Bだとしても、枠組みとか流れのロジックをコピーしている可能性もある。
    // なので、気をつけながらコピペはしないといけない。
    //
    // なんにせよ、コピペをしないで生きていくのは難しい...
    // ただ、コピペミスを起こすと本末転倒。
    // 事務作業効率のためにコピペをしているのにミスを起こしたら、
    // だったら0から手打ちした方がトータルでは早かったみたいな状況に。
    // コピペミスというは限りなく少ない確率にとどめたい。
    // $コピペされる側の努力としては修正箇所を減らすような努力をしておく
    // 一方で、コピペする側の努力...
    // $がんばるしかない
    // どうがんばるか？
    // 色々あるけど...
    // 一つの基本としてエディターの機能をしっかり使いこなす。

    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        int change = doBuyPassport(handedMoney, TWO_DAY_PRICE);
        Ticket ticket = new Ticket(TicketType.TWO_DAY, TWO_DAY_PRICE, 2);
        return new TicketBuyResult(ticket, change);
    }

    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        int change = doBuyPassport(handedMoney, FOUR_DAY_PRICE);
        Ticket ticket = new Ticket(TicketType.FOUR_DAY, FOUR_DAY_PRICE, 4);
        return new TicketBuyResult(ticket, change);
    }

    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        int change = doBuyPassport(handedMoney, NIGHT_ONLY_TWO_DAY_PRICE);
        Ticket ticket = new Ticket(TicketType.NIGHT_ONLY_TWO_DAY, NIGHT_ONLY_TWO_DAY_PRICE, 2);
        return new TicketBuyResult(ticket, change);
    }

    // done sugimoto publicのbuyとprivateのbuyを区別する小テクニック by jflute (2026/11/10)
    // 些細なことだけど、メソッド一覧で紛れて視認しにくくなる、かつ、会話上buyメソッドが曖昧になる。
    // e.g. doBuyPassport(), internalBuyPassport()
    private int doBuyPassport(Integer handedMoney, int price) {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
        --quantity;
        if (salesProceeds != null) { // second or more purchase
            salesProceeds = salesProceeds + price;
        } else { // first purchase
            salesProceeds = price;
        }
        return handedMoney - price;
    }

    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getQuantity() {
        return quantity;
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}

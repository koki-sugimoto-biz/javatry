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

import java.time.LocalTime;
import java.util.Objects;

/**
 * @author jflute
 * @author sugimoto
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: いいね、remainingDaysの名前、わかりやすい (入った日数ではないことが明示的) (2026/11/25)
    // TODO sugimoto インスタンス変数の並び順、Constructorの定義順と合わせたい。 by jflute (2026/12/24)
    // 同時に、finalなものと状態を示すもの、使い方がぜんぜん違うので、そこで分けたい。
    // インスタンス変数は、オブジェクトを理解する上で重要人物なので定義の体裁をしっかり整えておきたい。
    // (DBFluteのLikeSearchOptionの例、タグコメントのちょい紹介)
    private final TicketType ticketType;
    private int remainingDays;
    private final int displayPrice; // written on ticket, park guest can watch this
    // #1on1: alreadyInの意味は？ (2026/11/25)
    // $使い切ったらtrue
    // でも今実装が1日でも入ったらtrueになっている
    // done sugimoto ズレを直しましょう by jflute (2026/11/25)
    // alreadyInを廃止し、残り日数で判定するisUsedUp()に統一。

    // TODO sugimoto 定数の定義位置、Javaの慣習で、インスタンス変数よりも上 by jflute (2026/12/24)
    private static final LocalTime NIGHT_START_TIME = LocalTime.of(18, 0);

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    // #1on1: step6のOneDayのためのコンストラクターを互換のために残している？ (2026/11/25)
    // (BoothのOneDayでは使っていないようで)
    // $特別な意図があったっけ？
    // Boothでも使っているのであれば、OneDay用のコンストラクターで区別するためにやってるとかわかる。
    // でも、そうではないのでstep6のコードを極力変更させないためのコードなのかな？と。
    // done sugimoto あっても良いので、step6互換のために残しているコンストラクター、ってコメントが欲しい by jflute (2026/11/25)
    // step6互換のために残していたTicket(int displayPrice)は、step6で購入の戻り値を使うようにしたため廃止。

    public Ticket(TicketType ticketType, int displayPrice, int usableDays) {
        // #1on1: いいね、ticketTypeのnullチェック (2026/11/25)
        // 一方で、引数のnullチェックに関するポリシーとしては、どの程度やる？ってのはあります？
        // $マチマチではあるけど...Cなんかだと...難しい...引数の中に主役と脇役...
        // マチマチでも何かしらのポリシーが言語化できると良い。
        // TicketBoothのhandedMoneyはやっていないので、そのへん聞いてみた。
        // あと、主役と脇役の延長みたいな感じで、よく呼ばれるpublicメソッドかどうか？
        // という感じで何かしらの費用対効果の基準を考えてみると良いです。
        // (インスタンス変数に not null のコメント付ける話)
        this.ticketType = Objects.requireNonNull(ticketType, "ticketType");
        this.displayPrice = displayPrice;
        this.remainingDays = usableDays;
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // #1on1: 二つのdoInPark()の使い分けは？昼用？夜用？ (2026/12/09)
    // $こういう感じ:
    // o doInPark(): 昼用
    // o doInPark(entryTime): 夜用
    // $ふんわり夜用に必要だよなぁと...
    // なぜ夜用にdoInPark(entryTime)が必要なのか？doInPark()でも夜チケットでも動作するような？
    // $夜は特別な感覚
    // UnitTestのためでは？ → doInPark()だとUnitTest実行時間に結果が依存してしまう
    // $それもある
    // UnitTestではなくメインの呼び出し元で言うと、昼でも夜でもdoInPark()で問題なく動く。
    // なので、doInPark(entryTime) は UnitTest用なのかな？とも思えてしまう。
    // メインの呼び出し元は、呼び分ける必要があるのか？ないのか？そこが明確でない。
    // 呼び出し元の実装がブレるのは良くないので、コメントでもいいのでハッキリさせたいところ。
    //  done sugimoto 使い分けを明確にしましょう。(せめてコメント表現だけでも) by jflute (2026/12/09)
    // 下の修行がクリアできたらこのとぅどぅも要らなくなるけど...
    // 階段の途中のままは不安定で良くないので、いったん踊り場には立っておきたい。

    // 実際に入場する時用
    public void doInPark() {
        doInPark(LocalTime.now());
    }

    // TODO sugimoto 修行++: 夜用だとして、現在日時(now())を呼び出し元に入れてもらう想定ですが... by jflute (2026/12/09)
    // UnitTestは置いておいて、メインの呼び出し元で言うと、now()以外を入れられたらおかしくなっちゃう。
    // なので、せめてコメントで「絶対に now() 入れてね」って書いておきたいところ。
    // (絶対にこれを入れて欲しいという制限の強い特殊な引数)
    // 一方で、呼び出し元が指定した現在日時を使って夜入れるかチェックするってちょっと弱いような。
    // なのでなので、やはり現在日時は、メソッド内(受付側)で取得して判定したいところ。
    // ただそうすると、UnitTestが都合悪くなる。不安定なテスト結果になってしまう。
    // それをどうにか解決してうまくやりたいところ。

    // #1on1: UnitTest用のメソッドを、main用のメソッドが呼び出しているのが若干不安なので... (2026/12/24)
    // (UnitTest用だから、UnitTest用の処理を間違えて追加されちゃうとかみたいな勘違い)
    // 実処理をprivateメソッドにして、互いのdoInPark()から呼び出すみたいな構造もアリ。

    // UnitTest用
    public void doInPark(LocalTime entryTime) {
        Objects.requireNonNull(entryTime, "entryTime");
        if (isUsedUp()) {
            throw new IllegalStateException("Ticket is used up: displayedPrice=" + displayPrice);
        }
        // done sugimoto 他のnightが追加されるたびにifの条件を追加するのが大変なので... by jflute (2026/12/09)
        // もうちょいスマートにできないか？
        // 追加のときに少なくともこのif文は手を入れなくてもいいようにしたい。
        // どこかはいじらないといけないわけですが、ごちゃごちゃした中をいじらないようにしたい。
        // done sugimoto Nightの基準が18時ってところですが、変更するときにもうちょいわかりやすい場所に by jflute (2026/12/09)
        // 今だと、ごちゃごちゃしたifの中なので、18時を見つけづらい。$せめて定数？ → yes、そういうイメージ。
        // 単にローカル変数に出すだけでも改善はする。(気軽な小テクニックとして)
        // 定数にしたらよりハッキリ。でもどこの定数にする？ってのは選択肢あり。
        if (ticketType.isNightOnly() && entryTime.isBefore(NIGHT_START_TIME)) {
            throw new IllegalStateException("Outside admission hours: time=" + entryTime);
        }
        --remainingDays;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public TicketType getTicketType() {
        return ticketType;
    }

    public int getRemainingDays() {
        return remainingDays;
    }

    public boolean isUsedUp() {
        return remainingDays == 0;
    }

    public int getDisplayPrice() {
        return displayPrice;
    }

    // #1on1: 呼び出し側を isUsedUp() で直しちゃうかどうか？ (2026/11/25)
    // 実務でこういう場面があったら、直すかどうか？
    // $後回しにしちゃうたちだけど、AIもあるのでやれるかな!? (別チケットか!?)
    // この辺はまずはチームポリシー次第ではある。
    // 両方ある。律儀に別チケットもあれば、その場で修正していこうもある。
    // 理想は律儀に別チケット、プルリク差分も、テスト対象も最小限になるので。
    // ただ、その別チケット(リファクタリングチケット)、いつやる問題。
    // たいてい残ったままの現場が多い印象。
    // 定期的なリファクタリングタイムのお話。
    // なのでその場で修正のポリシーは、理想は達成できない想定で今やっちゃうという感じ。
    // (せめてコミットを分けようってのはある)
    // 理想を得ようとして、できなくて最下位を取ってしまう話。
    // 
    // 昨今のセキュリティ対策話と通じるところもある。
    // 別分野の話、定期点検。
    // リファクタリングとセキュリティはつながるところある。
    // (コードがきたないとセキュリティ危ないところがわかりにくい)
}

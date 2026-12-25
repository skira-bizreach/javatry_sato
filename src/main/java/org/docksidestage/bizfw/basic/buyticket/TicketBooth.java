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

// done sato せっかくなので @author を追加でお願いします by jflute (2026/11/06)

/**
 * @author jflute
 * @author sato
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
    // 修正前
    //    public void buyOneDayPassport(Integer handedMoney) {
    //        if (quantity <= 0) {
    //            throw new TicketSoldOutException("Sold out");
    //        }
    //        if (handedMoney < ONE_DAY_PRICE) {
    //            throw new TicketShortMoneyException("Short money: " + handedMoney);
    //        } else {
    //            --quantity;
    //        }
    //        if (salesProceeds != null) { // second or more purchase
    //            salesProceeds = salesProceeds + ONE_DAY_PRICE;
    //        } else { // first purchase
    //            salesProceeds = ONE_DAY_PRICE;
    //        }
    //    }
    //
    //    public int buyTwoDayPassport(Integer handedMoney) {
    //        if (quantity <= 0) {
    //            throw new TicketSoldOutException("Sold out");
    //        }
    //        if (handedMoney < TWO_DAY_PRICE) {
    //            throw new TicketShortMoneyException("Short money: " + handedMoney);
    //        } else {
    //            quantity -= 2;
    //        }
    //        if (salesProceeds != null) { // second or more purchase
    //            salesProceeds = salesProceeds + TWO_DAY_PRICE;
    //        } else { // first purchase
    //            salesProceeds = TWO_DAY_PRICE;
    //        }
    //        return handedMoney - TWO_DAY_PRICE;
    //    }
    // 修正後
    // #1on1: JavaDocについて。Javaのコードに紐づいた正式なコメント。 (2026/12/11)
    // メソッドとかクラスとかの直上の /** のコメント。
    // エディター上の補完などで表示されるので、相手に伝わりやすい。
    // done sato javadoc, 戻り値を追加したので @return も追加しましょう by jflute (2026/12/11)
    // 自分で書くところは日本語でOK。
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return 発行したチケットを返す、not null
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        // #1on1: いいね、業務の流れがわかりやすく、privateメソッドの粒度がいい感じ (2026/10/23)
        // (粒度がバラバラだと、読みづらくなるので)
        throwIfSoldOut(quantity);
        assertEnoughMoney(handedMoney, ONE_DAY_PRICE);
        calculateSalesProceeds(ONE_DAY_PRICE);
        Ticket oneDayPassport = new Ticket(ONE_DAY_PRICE, AdmissionDaysCategory.ONE_DAY, EntryTimeCategory.ALL_DAY);
        quantity -= oneDayPassport.getAdmissionDaysCategory().getAdmissionDays();
        return oneDayPassport;
    }

    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        throwIfSoldOut(quantity);
        assertEnoughMoney(handedMoney, TWO_DAY_PRICE);
        calculateSalesProceeds(TWO_DAY_PRICE);
        TicketBuyResult buyResult =
                new TicketBuyResult(TWO_DAY_PRICE, handedMoney, AdmissionDaysCategory.TWO_DAY, EntryTimeCategory.ALL_DAY);
        quantity -= buyResult.getTicket().getAdmissionDaysCategory().getAdmissionDays();
        return buyResult;
    }

    // #1on1: コピペしない構造の工夫も必要だけど、いざコピペするときに失敗しないテクニックもあると良い (2026/11/06)
    // 指差し確認、新規テキストでの一括置換、検索によるチェックなどなど
    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        throwIfSoldOut(quantity);
        assertEnoughMoney(handedMoney, FOUR_DAY_PRICE);
        // done sato この4とAdmissionDaysCategoryの4が同じであれば連動させた方が良い by jflute (2026/12/11)
        // 他のメソッドも直しました
        // TODO sato AdmissionDaysCategoryはこのメソッド内ですでに持ってるものなので... by jflute (2026/12/25)
        // それを使って getAdmissionDays() した方が素直かも。
        // e.g. AdmissionDaysCategory category = AdmissionDaysCategory.FOUR_DAY
        calculateSalesProceeds(FOUR_DAY_PRICE);
        TicketBuyResult buyResult =
                new TicketBuyResult(FOUR_DAY_PRICE, handedMoney, AdmissionDaysCategory.FOUR_DAY, EntryTimeCategory.ALL_DAY);
        quantity -= buyResult.getTicket().getAdmissionDaysCategory().getAdmissionDays();
        return buyResult;
    }

    public TicketBuyResult buyNightOnlyPassport(Integer handedMoney) {
        throwIfSoldOut(quantity);
        assertEnoughMoney(handedMoney, NIGHT_ONLY_TWO_DAY_PRICE);
        calculateSalesProceeds(NIGHT_ONLY_TWO_DAY_PRICE);
        TicketBuyResult buyResult =
                new TicketBuyResult(NIGHT_ONLY_TWO_DAY_PRICE, handedMoney, AdmissionDaysCategory.TWO_DAY, EntryTimeCategory.NIGHT_ONLY);
        quantity -= buyResult.getTicket().getAdmissionDaysCategory().getAdmissionDays();
        return buyResult;
    }

    // #1on1: 汎用buyPassport() と buyチケット種別() どっちをメイン？ (2026/12/11)
    // $buyPassport()をメインに。チケット種別が増えたときに、buyチケット種別()だと大変そう。
    // そういう意図がしっかりあるのであればGood。意図をどこかコメントに書いておくと良い。
    // (互換性のためにbuyチケット種別()を残しているのであれば、それもコメントで表現しておきましょう)
    // TODO sato その意図を、どこかのコメントで書いておきましょう。 by jflute (2026/12/11)
    // TODO sato 一方で、汎用buyPassport()とbuyチケット種別()で、実装を共有しましょう by jflute (2026/12/11)
    // 処理が独立していると本当に同じに処理になっているか？の保証がしづらいので。
    // 入り口だけの違いにしたいところ。

    // #1on1: ここもenumをしっかり作って使いこなすのを先に考えてOK。 (2026/11/27)
    // TODO sato 修行++: 汎用buyPassport()のアキレス腱をどうにか... by jflute (2026/12/11)
    // e.g. buyPassport(10000, AdmissionDaysCategory.FOUR_DAY, EntryTimeCategory.NIGHT_ONLY)
    // という存在しないチケット種別を指定することができちゃう。
    // (今のメソッドインターフェースの仕様だと、間違ったチケット種別を指定できてしまう)
    // 汎用buyPassport()方式でも、間違った組み合わせを指定できないようにしたいところ。
    // (実行時のエラーで落とすのではなく、コンパイルレベルで間違ってたら検知されるようにしたい)
    // hint1: "このif文をなくしたい" の修行と同時に治る(かも)。解決方法に関連が強い。
    public TicketBuyResult buyPassport(Integer handedMoney, AdmissionDaysCategory admissionDaysCategory,
            EntryTimeCategory entryTimeCategory) {
        throwIfSoldOut(quantity);
        int ticketPrice = getDisplayPrice(admissionDaysCategory, entryTimeCategory);
        assertEnoughMoney(handedMoney, ticketPrice);
        quantity -= admissionDaysCategory.getAdmissionDays();
        calculateSalesProceeds(ticketPrice);
        TicketBuyResult buyResult = new TicketBuyResult(ticketPrice, handedMoney, admissionDaysCategory, entryTimeCategory);
        return buyResult;
    }

    // TODO sato 修行++: このif文をなくしたい by jflute (2026/12/11)
    // なんで今このif文を使っているか？→入園可能日数と入園可能時間の2つの組み合わせでチケットの種類が決まるから
    // if文以外でどうやって組み合わせを決めるか
    // ちょっと調べた、recordとかがありそう、配列とかでなんとかなるか？
    private int getDisplayPrice(AdmissionDaysCategory admissionDaysCategory, EntryTimeCategory entryTimeCategory) {
        if (admissionDaysCategory == AdmissionDaysCategory.ONE_DAY && entryTimeCategory == EntryTimeCategory.ALL_DAY)
            return ONE_DAY_PRICE;
        else if (admissionDaysCategory == AdmissionDaysCategory.TWO_DAY && entryTimeCategory == EntryTimeCategory.ALL_DAY)
            return TWO_DAY_PRICE;
        else if (admissionDaysCategory == AdmissionDaysCategory.FOUR_DAY && entryTimeCategory == EntryTimeCategory.ALL_DAY)
            return FOUR_DAY_PRICE;
        else if (admissionDaysCategory == AdmissionDaysCategory.TWO_DAY && entryTimeCategory == EntryTimeCategory.NIGHT_ONLY)
            return NIGHT_ONLY_TWO_DAY_PRICE;
        else
            throw new IllegalArgumentException("Invalid combination of maxDays and entryTimeCategory");
    }

    // done sato isってメソッド名だと、ほぼほぼbooleanを戻すイメージをしてしまう by jflute (2026/10/23)
    // 例外をthrowするのであれば、checkSoldOut() とか assertQuantityExists() とか。
    // checkSoldOut(): 
    // assertQuantityExists():
    //
    // $売り切れという概念が頭に入りやすい
    // であれば、throwIfSoldOut(): みたいなのもアリ。
    // (stopIfSoldOut()も悪くないが、まあ直感性を優先してthrowってやっちゃうことも多い)
    //
    // checkSoldOut():
    // throwIfSoldOut():
    //
    // $checkは確認する、throwIfは二択(白黒ハッキリさせる)
    // checkして確認して「何をする？」という具体的なアクションが表現されていない。
    // 逆にいうと、非常に汎用的な表現方法ではあるので、中の実装に色々な選択肢がある。
    // 一方で、throwIfは白黒ハッキリさせてダメなら例外で落とす。非常にハッキリしている。
    //
    // checkSoldOut(): 具体的な方法を示さずに汎用的、読み手としては直感性は得られない
    // throwIfSoldOut(): 具体的な方法を示して直感的、ただ汎用性はないので変更時に変更多め
    //
    // 要は、メソッド名で汎用性を重視したいのか、直感性を重視したいのか、
    // (ボカしたいのか、ハッキリしたいのか)
    //
    // assertQuantityExists() は、これまたよく使われるもの。
    // assertという言葉が非常に明確で、assertの後は期待すること(正しいこと)が書かれる。
    // (checkだと、どっちで例外がthrowされるのか？そこも曖昧になる)
    // (SoldOutという言葉を重視するならちょっと使いづらいけど、そうじゃないときはよく使われる方法)
    //
    // done sato 少なくともisはやめて、↑の何かにしてみましょう by jflute (2026/10/23)

    // 何をしているかがよりわかりやすいかなと思ってthrowIfにしてみました
    private void throwIfSoldOut(int quantity) {
        if (quantity <= 0) {
            throw new TicketSoldOutException("Sold out");
        }
    }

    // #1on1: isSoldOut に対して hasEnoughMoney のイメージだったのがhaveになってるだけなのかなと。 (2026/10/23)
    // booleanイメージな感じだったら、haveよりはhasがよく使われる。(三単現の動詞)
    // なんにせよ元々booleanではないので、throwするメソッドなので、それを表現するメソッドの方が良い。
    // done sato もし↑がcheckSoldOutだったら、こっちもcheckShortMoneyの方が統一感はある by jflute (2026/10/23)
    // 一方で、こっちはすでにEnoughMoneyという言葉なので、assertEnoughMoneyが合う。

    // 上のメソッドをthrowIfにしたので、こっちを何にするか迷いどころですね
    // assertだと上のメソッドもassertで統一した方がいいのかなあとか思ったり
    // 一旦assertにしておきました
    // #1on1: SoldOutという言葉を重視したかったということなのでまあ御愛嬌の範疇なのでOK (2026/11/06)
    private void assertEnoughMoney(Integer handedMoney, int price) {
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }

    private void calculateSalesProceeds(int price) {
        if (salesProceeds != null) { // second or more purchase
            salesProceeds = salesProceeds + price;
        } else { // first purchase
            salesProceeds = price;
        }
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

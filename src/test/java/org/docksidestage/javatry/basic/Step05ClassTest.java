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
package org.docksidestage.javatry.basic;

import org.docksidestage.bizfw.basic.buyticket.AdmissionDaysCategory;
import org.docksidestage.bizfw.basic.buyticket.EntryTimeCategory;
import org.docksidestage.bizfw.basic.buyticket.Ticket;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.TicketBuyResult;
import org.docksidestage.unit.PlainTestCase;

/**
 * The test of class. <br>
 * Operate exercise as javadoc. If it's question style, write your answer before test execution. <br>
 * (javadocの通りにエクササイズを実施。質問形式の場合はテストを実行する前に考えて答えを書いてみましょう) <br>
 *
 * If ambiguous requirement exists, you can determine specification that seems appropriate. <br>
 * (要件が曖昧なところがあれば、適切だと思われる仕様を決めても良いです)
 *
 * @author jflute
 * @author kchan
 */
public class Step05ClassTest extends PlainTestCase {

    // ===================================================================================
    //                                                                          How to Use
    //                                                                          ==========
    /**
     * What string is sea variable at the method end? <br>
     * (メソッド終了時の変数 sea の中身は？)
     */
    public void test_class_howToUse_basic() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(7400);
        int sea = booth.getQuantity();
        log(sea); // your answer? => 9
    }

    // 正解
    // チケット少ないな
    // あとチケットの金額が安すぎて震えました
    // #1on1: そっかー (2026/10/09)
    // $悲しい

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_overpay() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => 10000 → class修正後は7400
    }

    // 正解
    // salesProceedsって売り上げ？か？ → 売却代金
    // お釣りはどうなっているんだ…？？？

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_nosales() {
        TicketBooth booth = new TicketBooth();
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => 0
    }

    // 不正解、null
    // 最初の購入まではnullだっていうのさっき読んだのに、売ってなかったら0やろ、の気持ちで0って書いた
    // 確認は大事ですね

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_wrongQuantity() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // your answer? => 9 → class修正後は10
    }

    private Integer doTest_class_ticket_wrongQuantity() {
        TicketBooth booth = new TicketBooth();
        int handedMoney = 7399;
        try {
            booth.buyOneDayPassport(handedMoney);
            fail("always exception but none");
        } catch (TicketShortMoneyException continued) {
            log("Failed to buy one-day passport: money=" + handedMoney, continued);
        }
        return booth.getQuantity();
    }

    // 正解
    // お金が足りなくて買えてないのになんでチケット枚数が減るんや…
    // #1on1: その感覚素晴らしい (2026/10/09)

    // ===================================================================================
    //                                                                           Let's fix
    //                                                                           =========
    /**
     * Fix the problem of ticket quantity reduction when short money. (Don't forget to fix also previous exercise answers) <br>
     * (お金不足でもチケットが減る問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_ticketQuantityReduction() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // should be max quantity, visual check here
    }
    // 買えなかったらチケットが減らないよ

    /**
     * Fix the problem of sales proceeds increased by handed money. (Don't forget to fix also previous exercise answers) <br>
     * (受け取ったお金の分だけ売上が増えていく問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_salesProceedsIncrease() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // should be same as one-day price, visual check here
    }
    // 売り上げ金額が正しくなったよ

    // #1on1: バグの種類 (2026/10/09)
    // お金不足でもチケットが減る問題: 複数行の流れのバグ
    //  → 1行1行は合ってて、前後関係がおかしいだけ、流れを見ないと気づかない
    //  → しかも、ShortMoneyが発生しなければ正常に動いちゃう (異常系を発生させないとバグにならない)
    //
    // 受け取ったお金の分だけ売上が増えていく問題: 単行のロジックのバグ
    //  → 比較的、見つけやすい (1行だけ見ればいいので)
    //
    // 実装者として、↑の違いがあることを意識して、流れのバグを起こさないように意識。
    // レビューワーとして、流れのバグは意識しないと見つけにくい。
    //
    // +あるふぁ: 変数名がシンプル過ぎると、単行バグも見つけづらくなる
    // e.g. handedMoney が money だと間違いっぽくなくなる

    // done jflute 次回ここから (2026/10/09)

    /**
     * Make method for buying two-day passport (price is 13200). (which can return change as method return value)
     * (TwoDayPassport (金額は13200) も買うメソッドを作りましょう (戻り値でお釣りをちゃんと返すように))
     */
    public void test_class_letsFix_makeMethod_twoday() {
        // uncomment after making the method
        //        TicketBooth booth = new TicketBooth();
        //        int money = 14000;
        //        int change = booth.buyTwoDayPassport(money);
        //        Integer sea = booth.getSalesProceeds() + change;
        //        log(sea); // should be same as money
        //
        //        // and show two-day passport quantity here
        //        log(booth.getQuantity());
    }
    // 2dayパスポートの場合、枚数は2枚減るのか、1枚減るのか
    // 曖昧な部分は定義していいらしいので、1dayが2枚、として2枚減らそう
    // お釣りが帰ってきて2dayパスポートが買えるようになったよ
    // 本当にチケットやすいな…

    /**
     * Recycle duplicate logics between one-day and two-day by e.g. private method in class. (And confirm result of both before and after) <br>
     * (OneDayとTwoDayで冗長なロジックがあったら、クラス内のprivateメソッドなどで再利用しましょう (修正前と修正後の実行結果を確認))
     */
    public void test_class_letsFix_refactor_recycle() {
        TicketBooth booth = new TicketBooth();
        booth.buyTwoDayPassport(15000);
        log(booth.getQuantity(), booth.getSalesProceeds()); // should be same as before-fix
    }

    // できた
    // 改めて見て、何日ぶん買うかまで引数とかにして共通化できるな、と思ったけど、メソッド名指定だからできないのか
    // #1on1: 既存の業務を解析して判断しているのGood (2026/10/23)
    // 提供側が日数固定の商品を出すスタイルのビジネスになっている。
    // 実装としては、メソッドで日数固定の商品を表現して、縛りを入れている。

    // ===================================================================================
    //                                                                           Challenge
    //                                                                           =========
    /**
     * Now you cannot get ticket if you buy one-day passport, so return Ticket class and do in-park. <br>
     * (OneDayPassportを買ってもチケットをもらえませんでした。戻り値でTicketクラスを戻すようにしてインしましょう)
     */
    public void test_class_moreFix_return_ticket() {
        // uncomment out after modifying the method
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        log(oneDayPassport.getDisplayPrice()); // should be same as one-day price
        log(oneDayPassport.isAlreadyIn()); // should be false
        oneDayPassport.doInPark();
        log(oneDayPassport.isAlreadyIn()); // should be true
    }
    // 出力みた、あっている

    /**
     * Now also you cannot get ticket if two-day passport, so return class that has ticket and change. <br>
     * (TwoDayPassportもチケットをもらえませんでした。チケットとお釣りを戻すクラスを作って戻すようにしましょう)
     */
    public void test_class_moreFix_return_whole() {
        // uncomment after modifying the method
        TicketBooth booth = new TicketBooth();
        int handedMoney = 20000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(handedMoney);
        Ticket twoDayPassport = buyResult.getTicket();
        int change = buyResult.getChange();
        log(twoDayPassport.getDisplayPrice() + change); // should be same as money
    }

    // 1dayパスのお釣りはどこいったんや
    // 戻り値の型を変えると別でエラーが出るのでコメントアウトした
    // 20000が出力されたのであっているはず？

    /**
     * Now you can use only one in spite of two-day passport, so fix Ticket to be able to handle plural days. <br>
     * (TwoDayPassportなのに一回しか利用できません。複数日数に対応できるようにTicketを修正しましょう)
     */
    public void test_class_moreFix_usePluralDays() {
        // your confirmation code here
        TicketBooth booth = new TicketBooth();
        int handedMoney = 20000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(handedMoney);
        Ticket twoDayPassport = buyResult.getTicket();
        twoDayPassport.doInPark();
        log(twoDayPassport.getParkCount()); // should be 1
        twoDayPassport.doInPark();
        log(twoDayPassport.getParkCount()); // should be 2
    }

    // どうやって1dayと2dayを区別するかを考えた時に、チケットの金額かなと思った
    // 本当はチケットクラスにそもそも何日ぶんのチケットを買うか、を渡せるようにして、クラス内で持つ方がいいのかなと思ったり
    // switch文とかif文だと、さらにチケットの種類が増えた時にコードが増える
    // ただまあここを治すと、他で呼び出している箇所にも影響があるので、一旦この方法でやった

    /**
     * Accurately determine whether type of bought ticket is two-day passport or not by if-statement. (fix Ticket classes if needed) <br>
     * (買ったチケットの種別がTwoDayPassportなのかどうかをif文で正確に判定してみましょう。(必要ならTicketクラスたちを修正))
     */
    public void test_class_moreFix_whetherTicketType() {
        // uncomment when you implement this exercise
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        showTicketIfNeeds(oneDayPassport);
        TicketBuyResult buyResult = booth.buyTwoDayPassport(20000);
        Ticket twoDayPassport = buyResult.getTicket();
        showTicketIfNeeds(twoDayPassport);
    }

    // done jflute 次回1on1ここから (2026/10/23)
    // uncomment when you implement this exercise
    private void showTicketIfNeeds(Ticket ticket) {
        // #1on1: NightOnlyは入って良いのかな？ (2026/11/06)
        // $あっNightも入る、今思った。書いた時はNightOnlyがなかった。
        // NightOnlyのエクササイズに来た時に、「あっ、あれやばい」って思えたか？
        // 元々は日数がチケット種別の識別子だったけど、新しい仕様追加でそれが変わってしまった。
        // シンプルな仕様時代の曖昧な概念が、新しい仕様追加で影響出るパターン。
        // 本来、日数の判定と、種別の判定というのは別物。(でもシンプルだったからたまたま一致しちゃってた)
        // done sato 修行++: 他の特殊なtwoDay(Nightなど)が入らないようにifを修正してみましょう by jflute (2026/11/06)
        // #1on1: Good, night が弾かれるようになっている (2026/12/25)
        // TODO sato 修行#: 「日数」という軸と「時間帯」という軸があるけど、それ以外の軸が増えても... by jflute (2026/12/25)
        // ifを修正しなくてもいいような実装にしておきたい。
        // (バケパチケットとか、食事チケットとか、何か新しい軸(Category)が増えてもifの修正しなくてもいいようにした)
        // hint1: このとぅどぅの解決で、他のとぅどぅが解決することもあるし...逆もしかり...

        // 入園日数を取る代わりに、2つの種別をそれぞれgetterで取得できるようにした
        if (ticket.getAdmissionDaysCategory() == AdmissionDaysCategory.TWO_DAY
                && ticket.getEntryTimeCategory() == EntryTimeCategory.ALL_DAY) { // write determination for two-day passport
            log("two-day passport");
        } else {
            log("other");
        }
    }

    // なぜか2dayパスポートを買う時に10000しか渡さず買えないコードになっていた

    // ===================================================================================
    //                                                                           Good Luck
    //                                                                           =========
    /**
     * Fix it to be able to buy four-day passport (price is 22400). <br>
     * (FourDayPassport (金額は22400) のチケットも買えるようにしましょう)
     */
    public void test_class_moreFix_wonder_four() {
        // your confirmation code here
        TicketBooth booth = new TicketBooth();
        TicketBuyResult buyResult = booth.buyFourDayPassport(30000);
        log(buyResult.getChange());
        Ticket passport = buyResult.getTicket();
    }
    // 日数が増えるほど、メソッドをまとめたくなる
    // #1on1: リファクタリング課題のところでやっていきましょう (2026/11/06)

    // 最近コードを書かなさすぎて、コードを書くのが遅くなっているのを感じてやばい
    // #1on1: 読むスキルを高めるための "コードを書く" という手段もあるので確かにやばい (2026/11/06)
    // まあjavatryが少しでもその機会になれば。「物事を考えること」にフォーカスを当ててスキルアップ。
    // まあまあ深く考えず、今目の前のこと一生懸命(最大限/手加減せず)立ち向かっていけば根本のスキルが上がって、
    // いざ別の仕事するとか内容が少しかわるとかあっても応用できる。

    /**
     * Fix it to be able to buy night-only two-day passport (price is 7400), which can be used at only night. <br>
     * (NightOnlyTwoDayPassport (金額は7400) のチケットも買えるようにしましょう。夜しか使えないようにしましょう)
     */
    public void test_class_moreFix_wonder_night() {
        // your confirmation code here
        TicketBooth booth = new TicketBooth();
        TicketBuyResult buyResult = booth.buyNightOnlyPassport(30000);
        log(buyResult.getChange());
        Ticket passport = buyResult.getTicket();
        passport.doInPark();
    }

    // 時間がなくなったので次はここから
    // 夜は17時からにして、時刻を見て比較する
    // 夜だけのチケット、って入場時に判別しないといけない
    // あと、これまで金額で何日入れるかを判定していたけど、これと1dayパスポートの値段が同じなので、金額での判定はやめる
    // 購入したいチケットが何日使えるか、とチケットの種類（all、night）を渡して、判別できるようにする必要がありそう
    // 種類をenumとかで定義するか？と思ったけど、色々増えてしまうな
    // 種類が違うってことは何か違うものがある→入園可能時間とかで管理できるか？
    // 入園可能時間でいけそう
    // コンストラクタの形を変えたらstep06でエラーになったので、コメントアウトしました
    // done sato 後でしっかり既存コード(step6)の辻褄が合うように修正しましょう by jflute (2026/11/06)
    // 戻しはしたんですけど、これでいいのか？という話ですね

    // 17時前に試したらちゃんと入れなかった
    // 17時以降は行けた
    // TODO sato 修行++: 自動テストが何時に動くかわからないので... by jflute (2026/11/06)
    // 何時に動いても、17時前と17時以降の両方の分岐のテストができるように工夫してみましょう。

    // これだけわからなかった
    // 今の時間を渡せるようにすればテストを任意の時刻で実行できると思ったけど
    // doInParkの引数を変えると他に影響が出る
    // テスト用に別メソッドだけ作るか？と思ったけど、ticketクラスにテスト用のメソッドが一個だけあるのも変だよね

    // ===================================================================================
    //                                                                         Bonus Stage
    //                                                                         ===========
    /**
     * Refactor the code to the best readable code you can think of. <br>
     * (自分の中で思う最高に可読性の高いコードにリファクタリングしてみましょう)
     */

    // 今の問題点を考えてみる
    // TicketBoothに同じようなメソッドが増えている
    // 日数と種別を渡して、どのパスポートかを判定したい
    // でもTicketクラスのコンストラクタはdisplayPriceしか渡せない
    // お客さんの流れをかんがえる
    // チケットブースにきて、このチケットをください、と指定して、お金を渡す
    // チケットブースは、選択されたチケットの種類を確認し、お金を受け取って、お金が足りていればそのチケットを発行して渡す、そしてお釣りを返す
    // チケットを発行するときに、日数と種別を指定する
    // コンストラクタは別に複数書けるけど、金額だけのコンストラクタを残しても意味がない
    // いったん他に思いつかないので、コンストラクタを増やす、けどその場しのぎだなあ
    // メソッドをまとめたけど、結局分岐してて、これもうーんって感じ
    // リファクタで迷って時間使ってしまった、1on1でこのあたり相談させてください
    //
    // #1on1: いいね、お客さんの流れをかんがえるの非常にGood (2026/11/27)
    // javatryとはいえ、業務をシミュレーションしたものなので、業務にフォーカス当てるのは素晴らしい。
    // 入園時間帯種別のenumを綺麗に仕上げてみてください。
    // enumの「サブの役割」をうまく使っていけば問題は解決するんじゃないかと思う。

    // 前回アドバイスいただいた部分から
    // まず入園時間帯種別のenumを仕上げる、入園時間のgetterを作った
    // getterと合わせて、時間の判定も、enum側で持たせれば他で判定を書かなくて済むと思ったので定義した
    // 同様に日数の種別を作る、今の入園時間帯種別のenumのリネームをする
    // 日数種別は作った
    // [チケットブースは、選択されたチケットの種類を確認し、お金を受け取って、お金が足りていればそのチケットを発行して渡す、そしてお釣りを返す]
    // ここで、チケットには入園時間帯種別と、日数種別がそれぞれ紐づく
    // からチケットクラスのコンストラクタにenumを渡すんだと思うんだけど
    // でもそれだとコンストラクタに金額しか渡せない制約は変わらないのでは？？
    // enumでstep06側を変えた（いいのかわからんけど）
    // でも他はいい感じかも、チケットブースのメソッドをまとめたところの分岐が多いのは気になるが
    // 入園時間帯種別と、日数種別でチケット金額は一位に決まるけど、それの分岐だもんな、別メソッドに分ければいいのか？
    public void test_class_moreFix_yourRefactoring() {
        // your confirmation code here
    }

    /**
     * Write intelligent JavaDoc comments seriously on the public classes/constructors/methods of the Ticket class. <br>
     * (Ticketクラスのpublicなクラス/コンストラクター/メソッドに、気の利いたJavaDocコメントを本気で書いてみましょう) <br>
     * <br>
     * Seriously → With the intention that the Ticket class (for example) becomes open source and is used by hundreds of people. <br>
     * (本気で → Ticketクラスが(例えば)オープンソースになって何百人の人から利用される想定のつもりで。)
     */
    public void test_class_moreFix_yourSuperJavaDoc() {
        // your confirmation code here
    }

    // ===================================================================================
    //                                                                         Devil Stage
    //                                                                         ===========
    /**
     * If your specification is to share inventory (quantity) between OneDay/TwoDay/...,
     * change the specification to separate inventory for each OneDay/TwoDay/.... <br>
     * (もし、OneDay/TwoDay/...で在庫(quantity)を共有する仕様になってたら、
     * OneDay/TwoDay/...ごとに在庫を分ける仕様に変えてみましょう)
     */
    public void test_class_moreFix_zonedQuantity() {
        // your confirmation code here
    }
}

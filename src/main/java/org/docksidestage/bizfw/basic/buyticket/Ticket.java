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

/**
 * @author jflute
 */
public class Ticket {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: いいね、inParkCount, max どちらも誤解のない直感的な変数名 (2026/10/23)
    // done sato max何？ってのは少し表現したいところ e.g. maxDays by jflute (2026/10/23)
    // 入園できる最大日数なので、Daysにした

    // done sato maxはfinal付けられないだろうか？ by jflute (2026/10/23)
    // defaultを設定しました

    // ただ、今finalを付けると Constructorで max初期化されてないエラーになる。
    // switch case でどこにもヒットしないことを考慮されていないので文法的にどうしてもそうなる。
    // なので網羅させてfinalを付けられるようにしてみましょう。
    private final int displayPrice; // written on ticket, park guest can watch this
    private boolean alreadyIn; // true means this ticket is unavailable
    private int inParkCount;
    private final AdmissionDaysCategory admissionDaysCategory;
    private final EntryTimeCategory entryTimeCategory;

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    //    public Ticket(int displayPrice) {
    //        this.displayPrice = displayPrice;
    //        this.inParkCount = 0;
    //        this.entryTimeCategory = EntryTimeCategory.ALL_DAY;
    //        switch (displayPrice) {
    //        case 7400:
    //            maxDays = 1;
    //            break;
    //        case 13200:
    //            maxDays = 2;
    //            break;
    //        case 22400:
    //            maxDays = 4;
    //            break;
    //        default:
    //            throw new IllegalArgumentException("登録されていないチケットの値段です" + displayPrice);
    //        }
    //    }

    // done jflute 次回、ここのConstructorのレビュー一緒に (2026/11/06)
    // #1on1: step5.javaの方で、enumの活用のヒントを出している (2026/11/27)
    public Ticket(int displayPrice, AdmissionDaysCategory admissionDaysCategory, EntryTimeCategory entryTimeCategory) {
        this.displayPrice = displayPrice;
        this.inParkCount = 0;
        this.admissionDaysCategory = admissionDaysCategory;
        this.entryTimeCategory = entryTimeCategory;
        //            if (entryTimeCategory == EntryTimeCategory.NIGHT_ONLY) {
        //                switch (displayPrice) {
        //                case 7400:
        //                    maxDays = 2;
        //                    break;
        //                default:
        //                    throw new IllegalArgumentException("登録されていないチケットの値段です" + displayPrice);
        //                }
        //            } else {
        //                switch (displayPrice) {
        //                case 7400:
        //                    maxDays = 1;
        //                    break;
        //                case 13200:
        //                    maxDays = 2;
        //                    break;
        //                case 22400:
        //                    maxDays = 4;
        //                    break;
        //                default:
        //                    throw new IllegalArgumentException("登録されていないチケットの値段です" + displayPrice);
        //                }
        //            }
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    public void doInPark() {
        // done sato 24時間常に落ちてるので、許された時間帯だったら入れるようにしましょう。 by jflute (2026/11/27)
        // #1on1: いいね、非常にわかりやすいメソッド名だから、間違い(違和感)にすぐに気付けた (2026/12/11)
        // isAvailableNow() で例外を投げているのが違和感。
        // 使い方が間違っているのか？実装が間違ってるのか？
        // → 両方だった → なので動作は正常に動いてしまっていた
        // done sato isAvailableNow() の逆で判定しないと意味がおかしい by jflute (2026/12/11)
        // 両方直しました
        //        if (!entryTimeCategory.isAvailableNow()) {
        //            throw new IllegalStateException("このチケットでは17時まで入園できません");
        //        }

        // #1on1: $二つの選択肢があることは理解して、こっちに決めた (2026/11/06)
        // OneDayのみ時代は、「1回入った == 使い切った」だった。
        // シンプルな仕様時代の曖昧な概念が、仕様追加で区別しないといけなくなった。
        // alreadyIn = true;

        // #1on1: 思考トレーニングとして、使い切った夜のみチケットで昼に入った時... (2026/12/11)
        // 先に「17時まで入園できません」が出てきて、17時になってからは使い切ってますエラーになる。
        // エラーの優先順位という考え方もある。

        // エラーの優先順位としてはもう使えない→入れない、にしたいけど、入れるかを判定しないと、入れなくてもinParkCountが増えてしまう
        // #1on1: "入れるかを判定しないと" なので、入れるかを判定すればOK (2026/12/25)
        // (したのとぅどぅと同じ)

        // あとこれ今思ったけど、9時前にチケット使うとALL_DAYでも入れない
        // それ自体は正常なんだけどエラーが17時まで、になるよな
        // そこはいったん直した
        // エラーの優先順位と、実装の兼ね合いが難しい
        // #1on1: 確かに！気づいたのは素晴らしい (2026/12/25)

        // TODO sato isAvailableNow()は必ず呼ばれる、というのであれば... by jflute (2026/12/25)
        // それがわかるような構造にした方が無難かなと。
        // その方がエラーメッセージの切り替えのためにCategoryを見てるってのが伝わる。
        //
        // e.g. 元のコード
        //if (entryTimeCategory == EntryTimeCategory.ALL_DAY && !entryTimeCategory.isAvailableNow()) {
        //    throw new IllegalStateException("このチケットでは9時まで入園できません");
        //} else if (entryTimeCategory == EntryTimeCategory.NIGHT_ONLY && !entryTimeCategory.isAvailableNow()) {
        //    throw new IllegalStateException("このチケットでは17時まで入園できません");
        //} else {
        //
        // ↓↓↓
        //
        // e.g.
        //if (!entryTimeCategory.isAvailableNow()) {
        //    if (entryTimeCategory == EntryTimeCategory.ALL_DAY) {
        //        throw new IllegalStateException("このチケットでは9時まで入園できません");
        //    } else if (entryTimeCategory == EntryTimeCategory.NIGHT_ONLY) {
        //        throw new IllegalStateException("このチケットでは17時まで入園できません");
        //    }
        //}
        // 一方で、throw new IllegalStateExcept... の行も1行に集約できる。
        // e.g.:
        //if (!entryTimeCategory.isAvailableNow()) {
        //    int beginningTime;
        //    if (entryTimeCategory == EntryTimeCategory.ALL_DAY) {
        //        beginningTime = 9;
        //    } else if (entryTimeCategory == EntryTimeCategory.NIGHT_ONLY) {
        //        beginningTime = 17;
        //    } else {
        //        throw new IllegalStateException("Unknown category: " + entryTimeCategory);
        //    }
        //    throw new IllegalStateException("このチケットでは" + beginningTime + "時まで入園できません");
        //}
        // 一方で一方で、ALL_DAYは9、NIGHT_ONLYは17、ってこの Ticket.java の中でしかわからないことだろうか？
        // 「ALL_DAYは9、NIGHT_ONLYは17」を決めている人は？どこか別のところ決まってないか？
        // e.g.
        //if (!entryTimeCategory.isAvailableNow()) {
        //    int beginningTime = entryTimeCategory.getEntryAvailableTime().getHour();
        //    throw new IllegalStateException("このチケットでは" + beginningTime + "時まで入園できません");
        //}
        // $もし開く時間が変わっても、呼び出し側のプログラムに修正は要らない
        // Ticket側が、Categoryの詳細に依存せずに、最低限やってほしいことだけお願いすることができている。
        // (「入れますか？」ってのと「何時からでしたっけ？」ってのをCategoryに聞くだけ)
        // ↑こういう抽象化のプログラミングをぼくらはやりたい。
        //
        // _/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/_/
        // こういう感じで、段階的にリファクタリングしていって、最終形を見つけていく、
        // っていう思考プロセスが大事。いったん目の前の踊り場を見つけていくことが大事。
        // 踊り場の繰り返しで最終形に辿り着く。
        // _/_/_/_/_/_/_/_/
        // TODO jflute 9:30とかに定義された場合も例外メッセージの日本語が変にならないように (2026/12/25)

        if (entryTimeCategory == EntryTimeCategory.ALL_DAY && !entryTimeCategory.isAvailableNow()) {
            throw new IllegalStateException("このチケットでは9時まで入園できません");
        } else if (entryTimeCategory == EntryTimeCategory.NIGHT_ONLY && !entryTimeCategory.isAvailableNow()) {
            throw new IllegalStateException("このチケットでは17時まで入園できません");
        } else {
            // 先に入園回数を数えて、入園可能日数と同じだったらalreadyInをtrueにする
            // 入園回数が入園可能日数より多かったらエラーにする、と思ったけど、alreadyInをそのまま判定に使えるなと思ってそうした
            inParkCount++;
        }

        // TODO sato 使い切ってからのinのたびにcountされるのが処理的に無駄ではある by jflute (2026/12/25)
        // countしなくても落とすことはできるはず。
        // inParkCountが、「入ろうとした回数」なのか？「入れた回数(入った回数)」なのか？
        // 今だと入ろうとした回数になっていて、入れた回数をロスしちゃってるとも言える。
        // 入れた回数は論理的には、AdmissionDaysと一致するので残ってなくてもいいものだけど...
        // 使い終わったチケットとして保持してる情報もれっきとしたデータベースと言える。
        // ($もともと増えちゃうのはどうにかしようとしていたが、チェックの兼ね合いで考えている)
        if (inParkCount == admissionDaysCategory.getAdmissionDays()) {
            // done sato alreadyInが、使い切ってからdoInPark()呼ばれたらtrueになっちゃってる by jflute (2026/12/11)
            // 使い切ったタイミングでtrueにしないといけない。
            alreadyIn = true;
        } else if (alreadyIn) {
            throw new IllegalStateException("Already in park by this ticket: displayedPrice=" + displayPrice);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public int getDisplayPrice() {
        return displayPrice;
    }

    public int getParkCount() {
        return inParkCount;
    }

    public AdmissionDaysCategory getAdmissionDaysCategory() {
        return admissionDaysCategory;
    }

    public EntryTimeCategory getEntryTimeCategory() {
        return entryTimeCategory;
    }

    //    public int getMaxDays() {
    //        return admissionDaysCategory.getAdmissionDays();
    //    }
    //
    // done sato isAlreadyIn()のニュアンスを変えずに互換を維持しないといけない by jflute (2026/11/06)
    // (厳密には、使っている箇所を一つ一つ調べて、どっちのニュアンスで使ってるかを確認する必要がある)
    // ベテランだと、twoDayが仕様追加された瞬間に、なんか危なさそう、って思う。
    // javatryのケーススタディで、今からでもそういうことを意識して業務仕様を解釈できると良い。
    //
    // 一方で、すでに alreadyIn という言葉自体が紛らわしいので、変えちゃったほうが良いものではある。
    // ただ、その場でバッと変えていいかどうかはチームのやり方に依る。
    // (deprecated運用テクニックの紹介)
    public boolean isAlreadyIn() {
        return alreadyIn;
    }
}

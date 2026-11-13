.class public final Lbr/com/corridacerta/core/OfferParser;
.super Ljava/lang/Object;
.source "OfferParser.java"


# static fields
.field private static final ACCEPT:Ljava/util/regex/Pattern;

.field private static final ADDRESS:Ljava/util/regex/Pattern;

.field private static final CASH:Ljava/util/regex/Pattern;

.field private static final CATEGORIES:[[Ljava/lang/String;

.field private static final DIST:Ljava/lang/String; = "(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\b"

.field private static final DIST_THEN_DUR:Ljava/util/regex/Pattern;

.field private static final DUR:Ljava/lang/String; = "(?:(\\d{1,2})\\s*h(?:oras?|rs?)?\\s*)?(\\d{1,3})\\s*min(?:utos?|s)?\\.?"

.field private static final DUR_THEN_DIST:Ljava/util/regex/Pattern;

.field private static final EXCL:Ljava/util/regex/Pattern;

.field private static final LONG:Ljava/util/regex/Pattern;

.field private static final MARKET:Ljava/util/regex/Pattern;

.field private static final NEW_PAX:Ljava/util/regex/Pattern;

.field private static final PRICE:Ljava/util/regex/Pattern;

.field private static final RATING_LOOSE:Ljava/util/regex/Pattern;

.field private static final RATING_NOTA:Ljava/util/regex/Pattern;

.field private static final RATING_STAR:Ljava/util/regex/Pattern;

.field private static final RATING_WITH_COUNT:Ljava/util/regex/Pattern;

.field private static final RS_PER_KM:Ljava/util/regex/Pattern;

.field private static final SEP:Ljava/lang/String; = "[^\\d]{0,25}?"

.field private static final STOP:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 37
    const-string v0, "(?:(\\d{1,2})\\s*h(?:oras?|rs?)?\\s*)?(\\d{1,3})\\s*min(?:utos?|s)?\\.?[^\\d]{0,25}?\\(?\\s*(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\b\\s*\\)?"

    const/4 v1, 0x2

    invoke-static {v0, v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;I)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->DUR_THEN_DIST:Ljava/util/regex/Pattern;

    .line 39
    const-string v0, "(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\b[^\\d]{0,25}?\\(?\\s*(?:(\\d{1,2})\\s*h(?:oras?|rs?)?\\s*)?(\\d{1,3})\\s*min(?:utos?|s)?\\.?\\s*\\)?"

    invoke-static {v0, v1}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;I)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->DIST_THEN_DUR:Ljava/util/regex/Pattern;

    .line 41
    const-string v0, "R\\$\\s*([\\d.,]+)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->PRICE:Ljava/util/regex/Pattern;

    .line 43
    const-string v0, "(?<![\\d.,$])([1-5][.,]\\d{1,2})\\s*\\(\\s*([\\d.]+)\\s*\\)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->RATING_WITH_COUNT:Ljava/util/regex/Pattern;

    .line 44
    const-string v0, "[\u2605\u2b50]\\s*([1-5][.,]\\d{1,2})"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->RATING_STAR:Ljava/util/regex/Pattern;

    .line 45
    const-string v0, "(?i)nota\\s*:?\\s*([1-5][.,]\\d{1,2})"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->RATING_NOTA:Ljava/util/regex/Pattern;

    .line 46
    const-string v0, "(?<![\\d.,$])([3-5][.,]\\d{2})(?![\\d.,]|\\s*(?:km|min|/|%|x|h\\b))"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->RATING_LOOSE:Ljava/util/regex/Pattern;

    .line 48
    const-string v0, "(?i)(aceitar|selecionar|aceite|toque para aceitar|confirmar corrida|nova corrida|nova solicita|nova viagem|recusar)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->ACCEPT:Ljava/util/regex/Pattern;

    .line 49
    const-string v0, "(?i)\\bparadas?\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->STOP:Ljava/util/regex/Pattern;

    .line 50
    const-string v0, "(?i)(passageiro novo|novo passageiro|novo usu[a\u00e1]rio|iniciante|primeira viagem|sem avalia)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->NEW_PAX:Ljava/util/regex/Pattern;

    .line 51
    const-string v0, "(?i)\\bdinheiro\\b"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->CASH:Ljava/util/regex/Pattern;

    .line 52
    const-string v0, "(?i)viagem longa"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->LONG:Ljava/util/regex/Pattern;

    .line 53
    const-string v0, "(?i)exclusiv"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->EXCL:Ljava/util/regex/Pattern;

    .line 54
    const-string v0, "(?i)(supermercado|hipermercado|atacad|mercado |assa[i\u00ed]|carrefour|atacad[a\u00e3]o)"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->MARKET:Ljava/util/regex/Pattern;

    .line 55
    const-string v0, "(?i)^(r\\.|rua|av\\.?|avenida|al\\.|alameda|rod\\.|rodovia|estr\\.|estrada|pra[c\u00e7]a|p[c\u00e7]a\\.?|travessa|tv\\.|largo|via|setor|quadra|qd\\.?)\\s"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->ADDRESS:Ljava/util/regex/Pattern;

    const/16 v0, 0xe

    .line 58
    new-array v0, v0, [[Ljava/lang/String;

    new-array v2, v1, [Ljava/lang/String;

    const-string v3, "uber\\s*black"

    const/4 v4, 0x0

    aput-object v3, v2, v4

    const/4 v3, 0x1

    const-string v5, "Black"

    aput-object v5, v2, v3

    aput-object v2, v0, v4

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "uberx|uber\\s+x\\b"

    aput-object v6, v2, v4

    const-string v6, "UberX"

    aput-object v6, v2, v3

    aput-object v2, v0, v3

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "priority"

    aput-object v6, v2, v4

    const-string v6, "Priority"

    aput-object v6, v2, v3

    aput-object v2, v0, v1

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "comfort"

    aput-object v6, v2, v4

    const-string v6, "Comfort"

    aput-object v6, v2, v3

    const/4 v6, 0x3

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "uber\\s*flash|\\bflash\\b"

    aput-object v6, v2, v4

    const-string v6, "Flash"

    aput-object v6, v2, v3

    const/4 v6, 0x4

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "uber\\s*moto"

    aput-object v6, v2, v4

    const-string v6, "Moto"

    aput-object v6, v2, v3

    const/4 v6, 0x5

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "juntos"

    aput-object v6, v2, v4

    const-string v6, "Juntos"

    aput-object v6, v2, v3

    const/4 v6, 0x6

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "envios"

    aput-object v6, v2, v4

    const-string v6, "Envios"

    aput-object v6, v2, v3

    const/4 v6, 0x7

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "99\\s*pop|\\bpop\\b"

    aput-object v6, v2, v4

    const-string v6, "99Pop"

    aput-object v6, v2, v3

    const/16 v6, 0x8

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "99\\s*taxi|\\bt\u00e1xi\\b|\\btaxi\\b"

    aput-object v6, v2, v4

    const-string v6, "99Taxi"

    aput-object v6, v2, v3

    const/16 v6, 0x9

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "negocia"

    aput-object v6, v2, v4

    const-string v6, "99Negocia"

    aput-object v6, v2, v3

    const/16 v6, 0xa

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "99\\s*moto"

    aput-object v6, v2, v4

    const-string v6, "99Moto"

    aput-object v6, v2, v3

    const/16 v6, 0xb

    aput-object v2, v0, v6

    new-array v2, v1, [Ljava/lang/String;

    const-string v6, "entrega"

    aput-object v6, v2, v4

    const-string v6, "Entrega"

    aput-object v6, v2, v3

    const/16 v6, 0xc

    aput-object v2, v0, v6

    new-array v1, v1, [Ljava/lang/String;

    const-string v2, "\\bblack\\b"

    aput-object v2, v1, v4

    aput-object v5, v1, v3

    const/16 v2, 0xd

    aput-object v1, v0, v2

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->CATEGORIES:[[Ljava/lang/String;

    .line 155
    const-string v0, "R\\$\\s*(\\d{1,2}[.,]\\d{1,2})\\s*/\\s*km"

    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v0

    sput-object v0, Lbr/com/corridacerta/core/OfferParser;->RS_PER_KM:Ljava/util/regex/Pattern;

    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 18
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method private static collect(Ljava/util/regex/Matcher;ZLjava/util/List;Ljava/util/List;)V
    .locals 14
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/util/regex/Matcher;",
            "Z",
            "Ljava/util/List<",
            "[I>;",
            "Ljava/util/List<",
            "[D>;)V"
        }
    .end annotation

    move-object v0, p0

    .line 225
    :goto_0
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result v1

    if-eqz v1, :cond_6

    const/4 v1, 0x4

    const/4 v2, 0x3

    const/4 v3, 0x2

    const/4 v4, 0x1

    if-eqz p1, :cond_0

    .line 227
    invoke-virtual {p0, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {p0, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {p0, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v1

    goto :goto_1

    .line 228
    :cond_0
    invoke-virtual {p0, v4}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v5

    invoke-virtual {p0, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {p0, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {p0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v1

    move-object v12, v6

    move-object v6, v1

    move-object v1, v12

    move-object v13, v5

    move-object v5, v2

    move-object v2, v13

    :goto_1
    const/4 v7, 0x0

    if-eqz v5, :cond_1

    .line 229
    invoke-static {v5}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v5

    mul-int/lit8 v5, v5, 0x3c

    goto :goto_2

    :cond_1
    move v5, v7

    :goto_2
    invoke-static {v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v6

    add-int/2addr v5, v6

    int-to-double v5, v5

    .line 230
    invoke-static {v2}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object v2

    if-nez v2, :cond_2

    goto :goto_0

    .line 232
    :cond_2
    const-string v8, "m"

    invoke-virtual {v8, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_3

    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v1

    const-wide v8, 0x408f400000000000L    # 1000.0

    div-double/2addr v1, v8

    invoke-static {v1, v2}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object v2

    .line 233
    :cond_3
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v8

    const-wide v10, 0x407f400000000000L    # 500.0

    cmpl-double v1, v8, v10

    if-gtz v1, :cond_5

    const-wide v8, 0x4082c00000000000L    # 600.0

    cmpl-double v1, v5, v8

    if-lez v1, :cond_4

    goto :goto_0

    .line 234
    :cond_4
    invoke-virtual {p0}, Ljava/util/regex/Matcher;->start()I

    move-result v1

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->end()I

    move-result v8

    filled-new-array {v1, v8}, [I

    move-result-object v1

    move-object/from16 v8, p2

    invoke-interface {v8, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 235
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v1

    new-array v3, v3, [D

    aput-wide v5, v3, v7

    aput-wide v1, v3, v4

    move-object/from16 v1, p3

    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto/16 :goto_0

    :cond_5
    move-object/from16 v8, p2

    move-object/from16 v1, p3

    goto/16 :goto_0

    :cond_6
    return-void
.end method

.method static findCategory(Ljava/lang/String;)Ljava/lang/String;
    .locals 6

    .line 264
    const-string v0, "pt-BR"

    invoke-static {v0}, Ljava/util/Locale;->forLanguageTag(Ljava/lang/String;)Ljava/util/Locale;

    move-result-object v0

    invoke-virtual {p0, v0}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object p0

    .line 265
    sget-object v0, Lbr/com/corridacerta/core/OfferParser;->CATEGORIES:[[Ljava/lang/String;

    array-length v1, v0

    const/4 v2, 0x0

    move v3, v2

    :goto_0
    if-ge v3, v1, :cond_1

    aget-object v4, v0, v3

    .line 266
    aget-object v5, v4, v2

    invoke-static {v5}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    move-result-object v5

    invoke-virtual {v5, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v5

    invoke-virtual {v5}, Ljava/util/regex/Matcher;->find()Z

    move-result v5

    if-eqz v5, :cond_0

    const/4 p0, 0x1

    aget-object p0, v4, p0

    return-object p0

    :cond_0
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    :cond_1
    const/4 p0, 0x0

    return-object p0
.end method

.method static findLegs(Ljava/lang/String;)Ljava/util/List;
    .locals 11
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            ")",
            "Ljava/util/List<",
            "[D>;"
        }
    .end annotation

    .line 202
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 203
    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 204
    sget-object v2, Lbr/com/corridacerta/core/OfferParser;->DUR_THEN_DIST:Ljava/util/regex/Pattern;

    invoke-virtual {v2, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v2

    const/4 v3, 0x1

    invoke-static {v2, v3, v0, v1}, Lbr/com/corridacerta/core/OfferParser;->collect(Ljava/util/regex/Matcher;ZLjava/util/List;Ljava/util/List;)V

    .line 205
    sget-object v2, Lbr/com/corridacerta/core/OfferParser;->DIST_THEN_DUR:Ljava/util/regex/Pattern;

    invoke-virtual {v2, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    const/4 v2, 0x0

    invoke-static {p0, v2, v0, v1}, Lbr/com/corridacerta/core/OfferParser;->collect(Ljava/util/regex/Matcher;ZLjava/util/List;Ljava/util/List;)V

    .line 208
    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result p0

    new-array v4, p0, [Ljava/lang/Integer;

    move v5, v2

    :goto_0
    if-ge v5, p0, :cond_0

    .line 209
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object v6

    aput-object v6, v4, v5

    add-int/lit8 v5, v5, 0x1

    goto :goto_0

    .line 210
    :cond_0
    new-instance v5, Lbr/com/corridacerta/core/OfferParser$$ExternalSyntheticLambda0;

    invoke-direct {v5, v0}, Lbr/com/corridacerta/core/OfferParser$$ExternalSyntheticLambda0;-><init>(Ljava/util/List;)V

    invoke-static {v4, v5}, Ljava/util/Arrays;->sort([Ljava/lang/Object;Ljava/util/Comparator;)V

    .line 213
    new-instance v5, Ljava/util/ArrayList;

    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    const/4 v6, -0x1

    move v7, v2

    :goto_1
    if-ge v7, p0, :cond_2

    .line 215
    aget-object v8, v4, v7

    .line 216
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    move-result v9

    invoke-interface {v0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v9

    check-cast v9, [I

    .line 217
    aget v10, v9, v2

    if-ge v10, v6, :cond_1

    goto :goto_2

    .line 218
    :cond_1
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    move-result v6

    invoke-interface {v1, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, [D

    invoke-interface {v5, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 219
    aget v6, v9, v3

    :goto_2
    add-int/lit8 v7, v7, 0x1

    goto :goto_1

    :cond_2
    return-object v5
.end method

.method static findPrice(Ljava/lang/String;)Ljava/lang/Double;
    .locals 6

    .line 186
    sget-object v0, Lbr/com/corridacerta/core/OfferParser;->PRICE:Ljava/util/regex/Pattern;

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    .line 187
    :cond_0
    :goto_0
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v1

    if-eqz v1, :cond_4

    .line 189
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->start()I

    move-result v1

    const/4 v2, 0x1

    sub-int/2addr v1, v2

    :goto_1
    if-ltz v1, :cond_1

    .line 191
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v3

    const/16 v4, 0x20

    if-ne v3, v4, :cond_1

    add-int/lit8 v1, v1, -0x1

    goto :goto_1

    :cond_1
    if-ltz v1, :cond_2

    .line 192
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    move-result v1

    const/16 v3, 0x2b

    if-ne v1, v3, :cond_2

    goto :goto_0

    .line 193
    :cond_2
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->end()I

    move-result v1

    invoke-virtual {p0, v1}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v1

    .line 194
    const-string v3, "(?s)^\\s*/.*"

    invoke-virtual {v1, v3}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_3

    goto :goto_0

    .line 195
    :cond_3
    invoke-virtual {v0, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v1

    invoke-static {v1}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object v1

    if-eqz v1, :cond_0

    .line 196
    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v2

    const-wide/16 v4, 0x0

    cmpl-double v2, v2, v4

    if-lez v2, :cond_0

    return-object v1

    :cond_4
    const/4 p0, 0x0

    return-object p0
.end method

.method static findRating(Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V
    .locals 10

    .line 240
    sget-object v0, Lbr/com/corridacerta/core/OfferParser;->RATING_WITH_COUNT:Ljava/util/regex/Pattern;

    invoke-virtual {v0, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    .line 241
    :goto_0
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v1

    const/4 v2, 0x2

    const/4 v3, 0x1

    if-eqz v1, :cond_2

    .line 242
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->start()I

    move-result v1

    invoke-static {p0, v1}, Lbr/com/corridacerta/core/OfferParser;->precededByMoney(Ljava/lang/String;I)Z

    move-result v1

    if-eqz v1, :cond_0

    goto :goto_0

    .line 243
    :cond_0
    invoke-virtual {v0, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v3

    iput-wide v3, p1, Lbr/com/corridacerta/core/Offer;->rating:D

    .line 244
    invoke-virtual {v0, v2}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p0

    const-string v0, "."

    const-string v1, ""

    invoke-virtual {p0, v0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object p0

    if-nez p0, :cond_1

    const/4 p0, -0x1

    goto :goto_1

    .line 245
    :cond_1
    invoke-virtual {p0}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v0

    invoke-static {v0, v1}, Ljava/lang/Math;->round(D)J

    move-result-wide v0

    long-to-int p0, v0

    :goto_1
    iput p0, p1, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    return-void

    :cond_2
    const/4 v0, 0x3

    .line 248
    new-array v1, v0, [Ljava/util/regex/Pattern;

    sget-object v4, Lbr/com/corridacerta/core/OfferParser;->RATING_STAR:Ljava/util/regex/Pattern;

    const/4 v5, 0x0

    aput-object v4, v1, v5

    sget-object v4, Lbr/com/corridacerta/core/OfferParser;->RATING_NOTA:Ljava/util/regex/Pattern;

    aput-object v4, v1, v3

    sget-object v4, Lbr/com/corridacerta/core/OfferParser;->RATING_LOOSE:Ljava/util/regex/Pattern;

    aput-object v4, v1, v2

    :goto_2
    if-ge v5, v0, :cond_6

    aget-object v2, v1, v5

    .line 249
    invoke-virtual {v2, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v2

    .line 250
    :cond_3
    :goto_3
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->find()Z

    move-result v4

    if-eqz v4, :cond_5

    .line 251
    invoke-virtual {v2, v3}, Ljava/util/regex/Matcher;->start(I)I

    move-result v4

    invoke-static {p0, v4}, Lbr/com/corridacerta/core/OfferParser;->precededByMoney(Ljava/lang/String;I)Z

    move-result v4

    if-eqz v4, :cond_4

    goto :goto_3

    .line 252
    :cond_4
    invoke-virtual {v2, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v4

    invoke-static {v4}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object v4

    if-eqz v4, :cond_3

    .line 253
    invoke-virtual {v4}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v6

    const-wide/high16 v8, 0x3ff0000000000000L    # 1.0

    cmpl-double v6, v6, v8

    if-ltz v6, :cond_3

    invoke-virtual {v4}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v6

    const-wide/high16 v8, 0x4014000000000000L    # 5.0

    cmpg-double v6, v6, v8

    if-gtz v6, :cond_3

    invoke-virtual {v4}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v0

    iput-wide v0, p1, Lbr/com/corridacerta/core/Offer;->rating:D

    return-void

    :cond_5
    add-int/lit8 v5, v5, 0x1

    goto :goto_2

    :cond_6
    return-void
.end method

.method static fixKm(Lbr/com/corridacerta/core/Offer;Ljava/lang/String;)V
    .locals 12

    .line 164
    iget-wide v0, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    const-wide/16 v2, 0x0

    cmpl-double v0, v0, v2

    const-wide/high16 v4, 0x4004000000000000L    # 2.5

    const/4 v1, 0x1

    const-wide/high16 v6, 0x4024000000000000L    # 10.0

    if-lez v0, :cond_0

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    cmpl-double v0, v8, v6

    if-ltz v0, :cond_0

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    iget-wide v10, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    div-double/2addr v8, v10

    cmpl-double v0, v8, v4

    if-lez v0, :cond_0

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    div-double/2addr v8, v6

    iput-wide v8, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->kmCorrected:Z

    .line 165
    :cond_0
    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    cmpl-double v0, v8, v2

    if-lez v0, :cond_1

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    cmpl-double v0, v8, v6

    if-ltz v0, :cond_1

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    iget-wide v10, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    div-double/2addr v8, v10

    cmpl-double v0, v8, v4

    if-lez v0, :cond_1

    iget-wide v4, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    div-double/2addr v4, v6

    iput-wide v4, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->kmCorrected:Z

    .line 166
    :cond_1
    sget-object v0, Lbr/com/corridacerta/core/OfferParser;->RS_PER_KM:Ljava/util/regex/Pattern;

    invoke-virtual {v0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p1

    .line 167
    invoke-virtual {p1}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-nez v0, :cond_2

    return-void

    .line 168
    :cond_2
    invoke-virtual {p1, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object p1

    invoke-static {p1}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object p1

    if-eqz p1, :cond_6

    .line 169
    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v4

    cmpg-double v0, v4, v2

    if-gtz v0, :cond_3

    goto :goto_1

    .line 170
    :cond_3
    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v4

    iput-wide v4, p0, Lbr/com/corridacerta/core/Offer;->platformRsKm:D

    .line 171
    iget-wide v4, p0, Lbr/com/corridacerta/core/Offer;->price:D

    invoke-virtual {p1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v6

    div-double/2addr v4, v6

    .line 172
    iget-wide v6, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    add-double/2addr v6, v8

    cmpg-double p1, v4, v2

    if-lez p1, :cond_6

    cmpg-double p1, v6, v2

    if-lez p1, :cond_6

    sub-double v8, v6, v4

    .line 173
    invoke-static {v8, v9}, Ljava/lang/Math;->abs(D)D

    move-result-wide v8

    div-double/2addr v8, v4

    const-wide v10, 0x3fc3333333333333L    # 0.15

    cmpg-double p1, v8, v10

    if-gtz p1, :cond_4

    goto :goto_1

    .line 175
    :cond_4
    iget-wide v8, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    cmpl-double p1, v8, v2

    if-lez p1, :cond_5

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    cmpg-double p1, v2, v4

    if-gez p1, :cond_5

    .line 176
    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    sub-double/2addr v4, v2

    iput-wide v4, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    goto :goto_0

    :cond_5
    div-double/2addr v4, v6

    .line 179
    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    mul-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    .line 180
    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    mul-double/2addr v2, v4

    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 182
    :goto_0
    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->kmCorrected:Z

    :cond_6
    :goto_1
    return-void
.end method

.method static synthetic lambda$findLegs$0(Ljava/util/List;Ljava/lang/Integer;Ljava/lang/Integer;)I
    .locals 3

    .line 210
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result v0

    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v0

    check-cast v0, [I

    const/4 v1, 0x0

    aget v0, v0, v1

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result v2

    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    check-cast v2, [I

    aget v2, v2, v1

    if-eq v0, v2, :cond_0

    .line 211
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, [I

    aget p1, p1, v1

    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    invoke-interface {p0, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [I

    aget p0, p0, v1

    invoke-static {p1, p0}, Ljava/lang/Integer;->compare(II)I

    move-result p0

    goto :goto_0

    .line 212
    :cond_0
    invoke-virtual {p2}, Ljava/lang/Integer;->intValue()I

    move-result p2

    invoke-interface {p0, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p2

    check-cast p2, [I

    const/4 v0, 0x1

    aget p2, p2, v0

    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    move-result p1

    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [I

    aget p0, p0, v0

    invoke-static {p2, p0}, Ljava/lang/Integer;->compare(II)I

    move-result p0

    :goto_0
    return p0
.end method

.method public static normalize(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    .line 276
    const-string v0, ""

    if-nez p0, :cond_0

    return-object v0

    .line 277
    :cond_0
    const-string v1, "[\\u00A0\\u2000-\\u200A\\u202F\\u205F\\u3000]"

    const-string v2, " "

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    const-string v1, "[\\u200B-\\u200F\\u2060\\uFEFF]"

    .line 278
    invoke-virtual {p0, v1, v0}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static num(Ljava/lang/String;)Ljava/lang/Double;
    .locals 5

    .line 283
    const-string v0, ","

    const/4 v1, 0x0

    if-nez p0, :cond_0

    return-object v1

    .line 284
    :cond_0
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p0

    const-string v2, "[.,]+$"

    const-string v3, ""

    invoke-virtual {p0, v2, v3}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    .line 285
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_1

    return-object v1

    .line 287
    :cond_1
    :try_start_0
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v2
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    const-string v4, "."

    if-eqz v2, :cond_2

    :try_start_1
    invoke-virtual {p0, v4, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {p0, v0, v4}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    return-object p0

    .line 288
    :cond_2
    const-string v0, "\\d+\\.\\d{1,2}"

    invoke-virtual {p0, v0}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_3

    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0

    return-object p0

    .line 289
    :cond_3
    invoke-virtual {p0, v4, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Ljava/lang/Double;->parseDouble(Ljava/lang/String;)D

    move-result-wide v2

    invoke-static {v2, v3}, Ljava/lang/Double;->valueOf(D)Ljava/lang/Double;

    move-result-object p0
    :try_end_1
    .catch Ljava/lang/NumberFormatException; {:try_start_1 .. :try_end_1} :catch_0

    return-object p0

    :catch_0
    return-object v1
.end method

.method public static parse(Ljava/lang/String;Ljava/util/List;)Lbr/com/corridacerta/core/Offer;
    .locals 9
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;)",
            "Lbr/com/corridacerta/core/Offer;"
        }
    .end annotation

    const/4 v0, 0x0

    if-eqz p1, :cond_8

    .line 71
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    move-result v1

    if-eqz v1, :cond_0

    goto/16 :goto_4

    .line 72
    :cond_0
    new-instance v1, Ljava/util/ArrayList;

    invoke-interface {p1}, Ljava/util/List;->size()I

    move-result v2

    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 73
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_1

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/lang/String;

    invoke-static {v2}, Lbr/com/corridacerta/core/OfferParser;->normalize(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    .line 74
    :cond_1
    const-string p1, "\n"

    invoke-static {p1, v1}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v2

    .line 75
    sget-object v3, Lbr/com/corridacerta/core/OfferParser;->ACCEPT:Ljava/util/regex/Pattern;

    invoke-virtual {v3, v2}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v3

    invoke-virtual {v3}, Ljava/util/regex/Matcher;->find()Z

    move-result v3

    .line 79
    invoke-static {v2}, Lbr/com/corridacerta/core/OfferParser;->pricePositions(Ljava/lang/String;)Ljava/util/List;

    move-result-object v4

    .line 80
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v5

    const/4 v6, 0x2

    if-lt v5, v6, :cond_7

    const/4 v1, 0x0

    move v5, v1

    .line 81
    :cond_2
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v6

    if-ge v5, v6, :cond_6

    .line 82
    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, [I

    aget v6, v6, v1

    add-int/lit8 v6, v6, -0x1

    .line 83
    invoke-static {v1, v6}, Ljava/lang/Math;->max(II)I

    move-result v6

    const/16 v7, 0xa

    invoke-virtual {v2, v7, v6}, Ljava/lang/String;->lastIndexOf(II)I

    move-result v6

    if-lez v6, :cond_3

    add-int/lit8 v8, v6, -0x1

    .line 84
    invoke-virtual {v2, v7, v8}, Ljava/lang/String;->lastIndexOf(II)I

    move-result v7

    goto :goto_1

    :cond_3
    const/4 v7, -0x1

    :goto_1
    if-gez v6, :cond_4

    move v7, v1

    goto :goto_2

    :cond_4
    add-int/lit8 v7, v7, 0x1

    :goto_2
    add-int/lit8 v5, v5, 0x1

    .line 86
    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v6

    if-ge v5, v6, :cond_5

    invoke-interface {v4, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v6

    check-cast v6, [I

    aget v6, v6, v1

    goto :goto_3

    :cond_5
    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v6

    .line 87
    :goto_3
    invoke-virtual {v2, v7, v6}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v6, p1}, Ljava/lang/String;->split(Ljava/lang/String;)[Ljava/lang/String;

    move-result-object v6

    invoke-static {v6}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    move-result-object v6

    invoke-static {p0, v6, v3}, Lbr/com/corridacerta/core/OfferParser;->parseSegment(Ljava/lang/String;Ljava/util/List;Z)Lbr/com/corridacerta/core/Offer;

    move-result-object v6

    if-eqz v6, :cond_2

    return-object v6

    :cond_6
    return-object v0

    .line 92
    :cond_7
    invoke-static {p0, v1, v3}, Lbr/com/corridacerta/core/OfferParser;->parseSegment(Ljava/lang/String;Ljava/util/List;Z)Lbr/com/corridacerta/core/Offer;

    move-result-object p0

    return-object p0

    :cond_8
    :goto_4
    return-object v0
.end method

.method private static parseSegment(Ljava/lang/String;Ljava/util/List;Z)Lbr/com/corridacerta/core/Offer;
    .locals 10
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            "Ljava/util/List<",
            "Ljava/lang/String;",
            ">;Z)",
            "Lbr/com/corridacerta/core/Offer;"
        }
    .end annotation

    .line 112
    const-string v0, "\n"

    invoke-static {v0, p1}, Ljava/lang/String;->join(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;

    move-result-object v0

    .line 113
    invoke-static {v0}, Lbr/com/corridacerta/core/OfferParser;->findPrice(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object v1

    const/4 v2, 0x0

    if-eqz v1, :cond_b

    .line 115
    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v3

    const-wide/high16 v5, 0x4010000000000000L    # 4.0

    cmpg-double v3, v3, v5

    if-ltz v3, :cond_b

    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v3

    const-wide v5, 0x40b3880000000000L    # 5000.0

    cmpl-double v3, v3, v5

    if-lez v3, :cond_0

    goto/16 :goto_5

    .line 117
    :cond_0
    invoke-static {v0}, Lbr/com/corridacerta/core/OfferParser;->findLegs(Ljava/lang/String;)Ljava/util/List;

    move-result-object v3

    .line 118
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    move-result v4

    if-eqz v4, :cond_1

    return-object v2

    .line 119
    :cond_1
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result v4

    const/4 v5, 0x2

    if-ge v4, v5, :cond_2

    if-nez p2, :cond_2

    return-object v2

    .line 121
    :cond_2
    new-instance p2, Lbr/com/corridacerta/core/Offer;

    invoke-direct {p2}, Lbr/com/corridacerta/core/Offer;-><init>()V

    .line 122
    iput-object p0, p2, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    .line 123
    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v1

    iput-wide v1, p2, Lbr/com/corridacerta/core/Offer;->price:D

    .line 124
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result p0

    const/4 v1, 0x0

    const/4 v2, 0x1

    if-ne p0, v2, :cond_3

    .line 125
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [D

    aget-wide v6, p0, v1

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripMin:D

    .line 126
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [D

    aget-wide v6, p0, v2

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 127
    iput-boolean v2, p2, Lbr/com/corridacerta/core/Offer;->partial:Z

    goto :goto_1

    .line 129
    :cond_3
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [D

    aget-wide v6, p0, v1

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    .line 130
    invoke-interface {v3, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p0

    check-cast p0, [D

    aget-wide v6, p0, v2

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    move p0, v2

    .line 131
    :goto_0
    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result v4

    if-ge p0, v4, :cond_4

    .line 132
    iget-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripMin:D

    invoke-interface {v3, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [D

    aget-wide v8, v4, v1

    add-double/2addr v6, v8

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripMin:D

    .line 133
    iget-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripKm:D

    invoke-interface {v3, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, [D

    aget-wide v8, v4, v2

    add-double/2addr v6, v8

    iput-wide v6, p2, Lbr/com/corridacerta/core/Offer;->tripKm:D

    add-int/lit8 p0, p0, 0x1

    goto :goto_0

    .line 137
    :cond_4
    :goto_1
    invoke-static {p2, v0}, Lbr/com/corridacerta/core/OfferParser;->fixKm(Lbr/com/corridacerta/core/Offer;Ljava/lang/String;)V

    invoke-static {p2, v0}, Lbr/com/corridacerta/core/OfferParser;->namedRoute(Lbr/com/corridacerta/core/Offer;Ljava/lang/String;)V

    .line 138
    invoke-static {v0, p2}, Lbr/com/corridacerta/core/OfferParser;->findRating(Ljava/lang/String;Lbr/com/corridacerta/core/Offer;)V

    .line 139
    invoke-static {v0}, Lbr/com/corridacerta/core/OfferParser;->findCategory(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    iput-object p0, p2, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    .line 140
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->STOP:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    if-nez p0, :cond_6

    invoke-interface {v3}, Ljava/util/List;->size()I

    move-result p0

    if-le p0, v5, :cond_5

    goto :goto_2

    :cond_5
    move p0, v1

    goto :goto_3

    :cond_6
    :goto_2
    move p0, v2

    :goto_3
    iput-boolean p0, p2, Lbr/com/corridacerta/core/Offer;->hasStop:Z

    .line 141
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->NEW_PAX:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    if-nez p0, :cond_7

    iget p0, p2, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    if-ltz p0, :cond_8

    iget p0, p2, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    const/16 v3, 0xa

    if-ge p0, v3, :cond_8

    :cond_7
    move v1, v2

    :cond_8
    iput-boolean v1, p2, Lbr/com/corridacerta/core/Offer;->newPassenger:Z

    .line 142
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->CASH:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    iput-boolean p0, p2, Lbr/com/corridacerta/core/Offer;->cash:Z

    .line 143
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->LONG:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    iput-boolean p0, p2, Lbr/com/corridacerta/core/Offer;->longTrip:Z

    .line 144
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->EXCL:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    iput-boolean p0, p2, Lbr/com/corridacerta/core/Offer;->exclusive:Z

    .line 145
    sget-object p0, Lbr/com/corridacerta/core/OfferParser;->MARKET:Ljava/util/regex/Pattern;

    invoke-virtual {p0, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object p0

    invoke-virtual {p0}, Ljava/util/regex/Matcher;->find()Z

    move-result p0

    iput-boolean p0, p2, Lbr/com/corridacerta/core/Offer;->marketPickup:Z

    .line 146
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p0

    :cond_9
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    move-result p1

    if-eqz p1, :cond_a

    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/String;

    .line 147
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object p1

    .line 148
    sget-object v0, Lbr/com/corridacerta/core/OfferParser;->ADDRESS:Ljava/util/regex/Pattern;

    invoke-virtual {v0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v0

    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z

    move-result v0

    if-eqz v0, :cond_9

    iget-object v0, p2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v0}, Ljava/util/List;->size()I

    move-result v0

    if-ge v0, v5, :cond_9

    iget-object v0, p2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    move-result v0

    if-nez v0, :cond_9

    iget-object v0, p2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_4

    :cond_a
    return-object p2

    :cond_b
    :goto_5
    return-object v2
.end method

.method public static platformFor(Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    const/4 v0, 0x0

    if-nez p0, :cond_0

    return-object v0

    .line 23
    :cond_0
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {p0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object p0

    .line 24
    const-string v1, "com.ubercab.driver"

    invoke-virtual {p0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_1

    const-string p0, "uber"

    return-object p0

    .line 25
    :cond_1
    const-string v1, "com.app99"

    invoke-virtual {p0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v1

    const-string v2, "99"

    if-nez v1, :cond_4

    invoke-virtual {p0, v2}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_2

    const-string v1, "driver"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-nez v1, :cond_4

    const-string v1, "motorista"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result v1

    if-eqz v1, :cond_2

    goto :goto_0

    .line 26
    :cond_2
    const-string v1, "indriver"

    invoke-virtual {p0, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    move-result p0

    if-eqz p0, :cond_3

    const-string p0, "indrive"

    return-object p0

    :cond_3
    return-object v0

    :cond_4
    :goto_0
    return-object v2
.end method

.method private static precededByMoney(Ljava/lang/String;I)Z
    .locals 2

    add-int/lit8 v0, p1, -0x4

    const/4 v1, 0x0

    .line 259
    invoke-static {v1, v0}, Ljava/lang/Math;->max(II)I

    move-result v0

    invoke-virtual {p0, v0, p1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object p0

    const-string p1, " "

    const-string v0, ""

    invoke-virtual {p0, p1, v0}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    .line 260
    const-string p1, "R$"

    invoke-virtual {p0, p1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result p1

    if-nez p1, :cond_0

    const-string p1, "+"

    invoke-virtual {p0, p1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result p1

    if-nez p1, :cond_0

    const-string p1, "$"

    invoke-virtual {p0, p1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result p0

    if-eqz p0, :cond_1

    :cond_0
    const/4 v1, 0x1

    :cond_1
    return v1
.end method

.method static pricePositions(Ljava/lang/String;)Ljava/util/List;
    .locals 6
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Ljava/lang/String;",
            ")",
            "Ljava/util/List<",
            "[I>;"
        }
    .end annotation

    .line 97
    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 98
    sget-object v1, Lbr/com/corridacerta/core/OfferParser;->PRICE:Ljava/util/regex/Pattern;

    invoke-virtual {v1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    move-result-object v1

    .line 99
    :cond_0
    :goto_0
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->find()Z

    move-result v2

    if-eqz v2, :cond_5

    .line 100
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->start()I

    move-result v2

    const/4 v3, 0x1

    sub-int/2addr v2, v3

    :goto_1
    if-ltz v2, :cond_1

    .line 101
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    move-result v4

    const/16 v5, 0x20

    if-ne v4, v5, :cond_1

    add-int/lit8 v2, v2, -0x1

    goto :goto_1

    :cond_1
    if-ltz v2, :cond_2

    .line 102
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    move-result v2

    const/16 v4, 0x2b

    if-ne v2, v4, :cond_2

    goto :goto_0

    .line 103
    :cond_2
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->end()I

    move-result v2

    invoke-virtual {p0, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    move-result-object v2

    const-string v4, "(?s)^\\s*/.*"

    invoke-virtual {v2, v4}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v2

    if-eqz v2, :cond_3

    goto :goto_0

    .line 104
    :cond_3
    invoke-virtual {v1, v3}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    move-result-object v2

    invoke-static {v2}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;

    move-result-object v2

    if-eqz v2, :cond_0

    .line 105
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    move-result-wide v2

    const-wide/16 v4, 0x0

    cmpg-double v2, v2, v4

    if-gtz v2, :cond_4

    goto :goto_0

    .line 106
    :cond_4
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->start()I

    move-result v2

    invoke-virtual {v1}, Ljava/util/regex/Matcher;->end()I

    move-result v3

    filled-new-array {v2, v3}, [I

    move-result-object v2

    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    goto :goto_0

    :cond_5
    return-object v0
.end method

.method private static namedRoute(Lbr/com/corridacerta/core/Offer;Ljava/lang/String;)V
    .locals 8
    const-string v0, "rota77"
    iget-object v1, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :done
    const-string v0, "(?i)\\b(embarque|destino)\\s*[-:]?\\s*\\(\\s*(\\d{1,3}(?:[.,]\\d{1,2})?)\\s*(km|m)\\b\\s*\\)"
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;
    move-result-object v0
    invoke-virtual {v0, p1}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;
    move-result-object v0
    const/4 v6, 0x0
    const/4 v7, 0x0
    :loop
    invoke-virtual {v0}, Ljava/util/regex/Matcher;->find()Z
    move-result v1
    if-eqz v1, :finish
    const/4 v1, 0x2
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;
    move-result-object v1
    invoke-static {v1}, Lbr/com/corridacerta/core/OfferParser;->num(Ljava/lang/String;)Ljava/lang/Double;
    move-result-object v1
    if-eqz v1, :done
    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D
    move-result-wide v2
    const/4 v1, 0x3
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;
    move-result-object v1
    const-string v4, "m"
    invoke-virtual {v4, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :unit
    const-wide v4, 0x408f400000000000L
    div-double/2addr v2, v4
    :unit
    const/4 v1, 0x1
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;
    move-result-object v1
    const-string v4, "embarque"
    invoke-virtual {v4, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
    move-result v1
    if-eqz v1, :trip
    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D
    add-int/lit8 v6, v6, 0x1
    goto :loop
    :trip
    iput-wide v2, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D
    add-int/lit8 v7, v7, 0x1
    goto :loop
    :finish
    const/4 v1, 0x1
    if-ne v6, v1, :incomplete
    if-ne v7, v1, :incomplete
    const/4 v1, 0x0
    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->partial:Z
    return-void
    :incomplete
    if-nez v6, :mark
    if-eqz v7, :done
    :mark
    iput-boolean v1, p0, Lbr/com/corridacerta/core/Offer;->partial:Z
    :done
    return-void
.end method

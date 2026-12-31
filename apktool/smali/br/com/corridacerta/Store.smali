.class public final Lbr/com/corridacerta/Store;
.super Ljava/lang/Object;
.source "Store.java"


# static fields
.field public static final EMPTY_KM_FACTOR:D = 1.15

.field private static final HISTORY_FILE:Ljava/lang/String; = "historico.json"

.field private static final MAX_HISTORY:I = 0xbb8

.field private static final PREFS:Ljava/lang/String; = "corrida_certa"

.field private static cache:Ljava/util/List;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;"
        }
    .end annotation
.end field


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 29
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static declared-synchronized add(Landroid/content/Context;Lbr/com/corridacerta/core/Offer;)V
    .locals 3

    const-class v0, Lbr/com/corridacerta/Store;

    monitor-enter v0

    .line 218
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v1

    const/4 v2, 0x0

    .line 219
    invoke-interface {v1, v2, p1}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 220
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result p1

    const/16 v2, 0xbb8

    if-le p1, v2, :cond_0

    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result p1

    add-int/lit8 p1, p1, -0x1

    invoke-interface {v1, p1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    goto :goto_0

    .line 221
    :cond_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 222
    monitor-exit v0

    return-void

    :catchall_0
    move-exception p0

    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw p0
.end method

.method public static baseRules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;
    .locals 4

    .line 131
    invoke-static {p0}, Lbr/com/corridacerta/Store;->migrate(Landroid/content/Context;)V

    .line 132
    invoke-static {p0}, Lbr/com/corridacerta/Store;->migrate3(Landroid/content/Context;)V

    .line 133
    invoke-static {p0}, Lbr/com/corridacerta/Store;->migrate4(Landroid/content/Context;)V

    .line 134
    invoke-static {p0}, Lbr/com/corridacerta/Store;->migrate5(Landroid/content/Context;)V

    .line 135
    invoke-static {p0}, Lbr/com/corridacerta/Store;->migrate6(Landroid/content/Context;)V

    .line 136
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 137
    new-instance v0, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    .line 138
    const-string v1, "kmGreen"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    .line 139
    const-string v1, "kmYellow"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    .line 140
    const-string v1, "hourGreen"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    .line 141
    const-string v1, "hourYellow"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    .line 142
    const-string v1, "ratingGreen"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    .line 143
    const-string v1, "ratingYellow"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    .line 144
    const-string v1, "minPrice"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    .line 145
    const-string v1, "maxPickupKm"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    .line 146
    const-string v1, "maxTripKm"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    .line 147
    const-string v1, "costPerKm"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    .line 148
    const-string v1, "stopIsYellow"

    iget-boolean v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    .line 149
    const-string v1, "newPaxIsYellow"

    iget-boolean v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    .line 150
    const-string v1, "cashIsYellow"

    iget-boolean v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    .line 151
    const-string v1, "binary"

    iget-boolean v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    .line 152
    const-string v1, "smallRidePrice"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    .line 153
    const-string v1, "smallRideMinKm"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    .line 154
    const-string v1, "bigRidePrice"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    .line 155
    const-string v1, "bigRideMinKm"

    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    invoke-static {p0, v1, v2, v3}, Lbr/com/corridacerta/Store;->d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    return-object v0
.end method

.method public static declared-synchronized clear(Landroid/content/Context;)V
    .locals 2

    const-class v0, Lbr/com/corridacerta/Store;

    monitor-enter v0

    .line 231
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v1

    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 232
    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 233
    monitor-exit v0

    return-void

    :catchall_0
    move-exception p0

    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw p0
.end method

.method private static csv(Ljava/lang/String;)Ljava/lang/String;
    .locals 4

    .line 312
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\""

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v2, "\'"

    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    const-string v2, "\n"

    const-string v3, " "

    invoke-virtual {p0, v2, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    move-result-object p0

    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p0

    invoke-virtual {p0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method private static d(Landroid/content/SharedPreferences;Ljava/lang/String;D)D
    .locals 0

    double-to-float p2, p2

    .line 175
    invoke-interface {p0, p1, p2}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result p0

    float-to-double p0, p0

    return-wide p0
.end method

.method static fromJson(Lorg/json/JSONObject;)Lbr/com/corridacerta/core/Offer;
    .locals 6

    .line 263
    new-instance v0, Lbr/com/corridacerta/core/Offer;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Offer;-><init>()V

    .line 264
    const-string v1, "id"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Offer;->id:J

    .line 265
    const-string v1, "pl"

    const-string v2, "uber"

    invoke-virtual {p0, v1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    iput-object v1, v0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    .line 266
    const-string v1, "cat"

    const-string v2, ""

    invoke-virtual {p0, v1, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    .line 267
    invoke-virtual {v1}, Ljava/lang/String;->isEmpty()Z

    move-result v2

    if-eqz v2, :cond_0

    const/4 v1, 0x0

    :cond_0
    iput-object v1, v0, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    .line 268
    const-string v1, "price"

    const-wide/16 v2, 0x0

    invoke-virtual {p0, v1, v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->price:D

    .line 269
    const-string v1, "pMin"

    invoke-virtual {p0, v1, v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    .line 270
    const-string v1, "pKm"

    invoke-virtual {p0, v1, v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    .line 271
    const-string v1, "tMin"

    invoke-virtual {p0, v1, v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    .line 272
    const-string v1, "tKm"

    invoke-virtual {p0, v1, v2, v3}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 273
    const-string v1, "rating"

    const-wide/high16 v4, -0x4010000000000000L    # -1.0

    invoke-virtual {p0, v1, v4, v5}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v4

    cmpg-double v1, v4, v2

    if-gez v1, :cond_1

    const-wide/high16 v4, 0x7ff8000000000000L    # Double.NaN

    .line 274
    :cond_1
    iput-wide v4, v0, Lbr/com/corridacerta/core/Offer;->rating:D

    .line 275
    const-string v1, "rCount"

    const/4 v2, -0x1

    invoke-virtual {p0, v1, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;I)I

    move-result v1

    iput v1, v0, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    .line 276
    const-string v1, "stop"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->hasStop:Z

    .line 277
    const-string v1, "new"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->newPassenger:Z

    .line 278
    const-string v1, "cash"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->cash:Z

    .line 279
    const-string v1, "long"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->longTrip:Z

    .line 280
    const-string v1, "excl"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->exclusive:Z

    .line 281
    const-string v1, "mkt"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->marketPickup:Z

    .line 282
    const-string v1, "partial"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->partial:Z

    .line 283
    const-string v1, "acc"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v1

    iput-boolean v1, v0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    .line 284
    const-string v1, "addr"

    invoke-virtual {p0, v1}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object p0

    if-eqz p0, :cond_2

    const/4 v1, 0x0

    .line 285
    :goto_0
    invoke-virtual {p0}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-ge v1, v2, :cond_2

    iget-object v2, v0, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-virtual {p0, v1}, Lorg/json/JSONArray;->optString(I)Ljava/lang/String;

    move-result-object v3

    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    add-int/lit8 v1, v1, 0x1

    goto :goto_0

    :cond_2
    return-object v0
.end method

.method public static declared-synchronized history(Landroid/content/Context;)Ljava/util/List;
    .locals 7
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/content/Context;",
            ")",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;"
        }
    .end annotation

    const-class v0, Lbr/com/corridacerta/Store;

    monitor-enter v0

    .line 202
    :try_start_0
    sget-object v1, Lbr/com/corridacerta/Store;->cache:Ljava/util/List;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    if-eqz v1, :cond_0

    monitor-exit v0

    return-object v1

    .line 203
    :cond_0
    :try_start_1
    new-instance v1, Ljava/util/ArrayList;

    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    sput-object v1, Lbr/com/corridacerta/Store;->cache:Ljava/util/List;

    .line 204
    new-instance v1, Ljava/io/File;

    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object p0

    const-string v2, "historico.json"

    invoke-direct {v1, p0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 205
    invoke-virtual {v1}, Ljava/io/File;->exists()Z

    move-result p0

    if-nez p0, :cond_1

    sget-object p0, Lbr/com/corridacerta/Store;->cache:Ljava/util/List;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    monitor-exit v0

    return-object p0

    .line 206
    :cond_1
    :try_start_2
    new-instance p0, Ljava/io/FileInputStream;

    invoke-direct {p0, v1}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 207
    :try_start_3
    invoke-virtual {v1}, Ljava/io/File;->length()J

    move-result-wide v1

    long-to-int v1, v1

    new-array v2, v1, [B

    const/4 v3, 0x0

    move v4, v3

    :goto_0
    if-ge v4, v1, :cond_2

    sub-int v5, v1, v4

    .line 209
    invoke-virtual {p0, v2, v4, v5}, Ljava/io/FileInputStream;->read([BII)I

    move-result v5

    if-lez v5, :cond_2

    add-int/2addr v4, v5

    goto :goto_0

    .line 210
    :cond_2
    new-instance v1, Lorg/json/JSONArray;

    new-instance v5, Ljava/lang/String;

    sget-object v6, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-direct {v5, v2, v3, v4, v6}, Ljava/lang/String;-><init>([BIILjava/nio/charset/Charset;)V

    invoke-direct {v1, v5}, Lorg/json/JSONArray;-><init>(Ljava/lang/String;)V

    .line 211
    :goto_1
    invoke-virtual {v1}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-ge v3, v2, :cond_3

    sget-object v2, Lbr/com/corridacerta/Store;->cache:Ljava/util/List;

    invoke-virtual {v1, v3}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v4

    invoke-static {v4}, Lbr/com/corridacerta/Store;->fromJson(Lorg/json/JSONObject;)Lbr/com/corridacerta/core/Offer;

    move-result-object v4

    invoke-interface {v2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    add-int/lit8 v3, v3, 0x1

    goto :goto_1

    .line 212
    :cond_3
    :try_start_4
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    goto :goto_3

    :catchall_0
    move-exception v1

    .line 206
    :try_start_5
    invoke-virtual {p0}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    goto :goto_2

    :catchall_1
    move-exception p0

    :try_start_6
    invoke-virtual {v1, p0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_2
    throw v1
    :try_end_6
    .catch Ljava/lang/Exception; {:try_start_6 .. :try_end_6} :catch_0
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 214
    :catch_0
    :goto_3
    :try_start_7
    sget-object p0, Lbr/com/corridacerta/Store;->cache:Ljava/util/List;
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    monitor-exit v0

    return-object p0

    :catchall_2
    move-exception p0

    :try_start_8
    monitor-exit v0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    throw p0
.end method

.method private static migrate(Landroid/content/Context;)V
    .locals 5

    .line 39
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const/4 v0, 0x1

    .line 40
    const-string v1, "rulesVersion"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x2

    if-lt v0, v2, :cond_0

    return-void

    .line 41
    :cond_0
    new-instance v0, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    .line 42
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    double-to-float v3, v3

    const-string v4, "kmGreen"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    double-to-float v3, v3

    const-string v4, "kmYellow"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    double-to-float v3, v3

    .line 43
    const-string v4, "hourGreen"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    double-to-float v3, v3

    const-string v4, "hourYellow"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    double-to-float v0, v3

    .line 44
    const-string v3, "costPerKm"

    invoke-interface {p0, v3, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "fuelPrice"

    const v3, 0x40cfae14    # 6.49f

    .line 45
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "kmPerL"

    const/high16 v3, 0x41200000    # 10.0f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "rentWeek"

    const v3, 0x4460c000    # 899.0f

    .line 46
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "kmWeek"

    const v3, 0x451c4000    # 2500.0f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "otherPerKm"

    const/4 v3, 0x0

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "weeklyGoal"

    const/16 v3, 0x50

    .line 47
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    .line 48
    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method private static migrate3(Landroid/content/Context;)V
    .locals 6

    .line 53
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 54
    const-string v0, "rulesVersion"

    const/4 v1, 0x1

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v2

    const/4 v3, 0x3

    if-lt v2, v3, :cond_0

    return-void

    .line 55
    :cond_0
    new-instance v2, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {v2}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    .line 56
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v4, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    double-to-float v4, v4

    const-string v5, "kmGreen"

    invoke-interface {p0, v5, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v4, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    double-to-float v4, v4

    const-string v5, "kmYellow"

    invoke-interface {p0, v5, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v4, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    double-to-float v4, v4

    .line 57
    const-string v5, "hourGreen"

    invoke-interface {p0, v5, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v4, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    double-to-float v4, v4

    const-string v5, "hourYellow"

    invoke-interface {p0, v5, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v4, v2, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    double-to-float v2, v4

    .line 58
    const-string v4, "costPerKm"

    invoke-interface {p0, v4, v2}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "binary"

    invoke-interface {p0, v2, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "fuelPrice"

    const v4, 0x40c51eb8    # 6.16f

    .line 59
    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "kmPerL"

    const/high16 v4, 0x41480000    # 12.5f

    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "rentWeek"

    const/high16 v4, 0x447a0000    # 1000.0f

    .line 60
    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "kmWeek"

    const v4, 0x44bb8000    # 1500.0f

    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "otherPerKm"

    const/4 v4, 0x0

    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "weeklyGoal"

    const/4 v4, 0x0

    .line 61
    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "dailyGoal"

    const/16 v4, 0x190

    invoke-interface {p0, v2, v4}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v2, "vibrate"

    invoke-interface {p0, v2, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    .line 62
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method private static migrate4(Landroid/content/Context;)V
    .locals 5

    .line 67
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const/4 v0, 0x1

    .line 68
    const-string v1, "rulesVersion"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x4

    if-lt v0, v2, :cond_0

    return-void

    .line 69
    :cond_0
    new-instance v0, Lbr/com/corridacerta/core/Analyzer$Rules;

    invoke-direct {v0}, Lbr/com/corridacerta/core/Analyzer$Rules;-><init>()V

    .line 70
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    double-to-float v3, v3

    const-string v4, "kmGreen"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    double-to-float v3, v3

    const-string v4, "kmYellow"

    invoke-interface {p0, v4, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    double-to-float v0, v3

    .line 71
    const-string v3, "costPerKm"

    invoke-interface {p0, v3, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "kmPerL"

    const/high16 v3, 0x41500000    # 13.0f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    .line 72
    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method private static migrate5(Landroid/content/Context;)V
    .locals 4

    .line 77
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const/4 v0, 0x1

    .line 78
    const-string v1, "rulesVersion"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x5

    if-lt v0, v2, :cond_0

    return-void

    .line 79
    :cond_0
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "costPerKm"

    const v3, 0x3ef0a3d7    # 0.47f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "franchiseKm"

    const/16 v3, 0x5dc

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "excessPerKm"

    const/high16 v3, 0x3f400000    # 0.75f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "minAfterFranchise"

    const v3, 0x3fe66666    # 1.8f

    .line 80
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method private static migrate6(Landroid/content/Context;)V
    .locals 4

    .line 85
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    const/4 v0, 0x1

    .line 86
    const-string v1, "rulesVersion"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v0

    const/4 v2, 0x6

    if-lt v0, v2, :cond_0

    return-void

    .line 87
    :cond_0
    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "minPrice"

    const/high16 v3, 0x40c00000    # 6.0f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "smallRidePrice"

    const/high16 v3, 0x41200000    # 10.0f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "smallRideMinKm"

    const v3, 0x3fe66666    # 1.8f

    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "on_uber"

    const/4 v3, 0x0

    .line 88
    invoke-interface {p0, v0, v3}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0, v1, v2}, Landroid/content/SharedPreferences$Editor;->putInt(Ljava/lang/String;I)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public static pkgFor(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;
    .locals 3

    const-string v0, "rota77"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :rota_other
    const-string v0, "br.com.rota77.taxi.drivermachine"
    goto :goto_0
    :rota_other
    .line 183
    const-string v0, "uber"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_0

    const-string v0, "com.ubercab.driver"

    goto :goto_0

    .line 184
    :cond_0
    const-string v0, "99"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_1

    const-string v0, "com.app99.driver"

    goto :goto_0

    :cond_1
    const-string v0, "sinet.startup.inDriver"

    .line 185
    :goto_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    new-instance v1, Ljava/lang/StringBuilder;

    const-string v2, "pkg_"

    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-interface {p0, p1, v0}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static platformEnabled(Landroid/content/Context;Ljava/lang/String;)Z
    .locals 2
    const-string v0, "99"
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :platform_not99
    const/4 v0, 0x0
    return v0
    :platform_not99

    .line 179
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "on_"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    const/4 v0, 0x1

    invoke-interface {p0, p1, v0}, Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z

    move-result p0

    return p0
.end method

.method public static platformFor(Landroid/content/Context;Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 5

    const/4 v0, 0x0

    if-nez p1, :cond_0

    return-object v0

    .line 191
    :cond_0
    invoke-virtual {p1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    move-result-object p1

    .line 192
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-eqz v1, :cond_1

    return-object v0

    :cond_1
    const/4 v0, 0x4

    .line 193
    new-array v1, v0, [Ljava/lang/String;

    const-string v2, "uber"

    const/4 v3, 0x0

    aput-object v2, v1, v3

    const-string v2, "99"

    const/4 v4, 0x1

    aput-object v2, v1, v4

    const/4 v2, 0x2

    const-string v4, "indrive"

    aput-object v4, v1, v2

    const/4 v2, 0x3
    const-string v4, "rota77"
    aput-object v4, v1, v2
    :goto_0
    if-ge v3, v0, :cond_3

    aget-object v2, v1, v3

    .line 194
    invoke-static {p0, v2}, Lbr/com/corridacerta/Store;->pkgFor(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v4}, Ljava/lang/String;->trim()Ljava/lang/String;

    move-result-object v4

    invoke-virtual {p1, v4}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    move-result v4

    if-eqz v4, :cond_2

    return-object v2

    :cond_2
    add-int/lit8 v3, v3, 0x1

    goto :goto_0

    .line 196
    :cond_3
    invoke-static {p1}, Lbr/com/corridacerta/core/OfferParser;->platformFor(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method public static prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;
    .locals 2

    .line 32
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    move-result-object p0

    const-string v0, "corrida_certa"

    const/4 v1, 0x0

    invoke-virtual {p0, v0, v1}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;

    move-result-object p0

    return-object p0
.end method

.method public static declared-synchronized remove(Landroid/content/Context;J)V
    .locals 5

    const-class v0, Lbr/com/corridacerta/Store;

    monitor-enter v0

    .line 225
    :try_start_0
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v1

    const/4 v2, 0x0

    .line 226
    :goto_0
    invoke-interface {v1}, Ljava/util/List;->size()I

    move-result v3

    if-ge v2, v3, :cond_1

    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lbr/com/corridacerta/core/Offer;

    iget-wide v3, v3, Lbr/com/corridacerta/core/Offer;->id:J

    cmp-long v3, v3, p1

    if-nez v3, :cond_0

    invoke-interface {v1, v2}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    goto :goto_1

    :cond_0
    add-int/lit8 v2, v2, 0x1

    goto :goto_0

    .line 227
    :cond_1
    :goto_1
    invoke-static {p0}, Lbr/com/corridacerta/Store;->save(Landroid/content/Context;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 228
    monitor-exit v0

    return-void

    :catchall_0
    move-exception p0

    :try_start_1
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    throw p0
.end method

.method public static rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;
    .locals 7

    .line 117
    invoke-static {p0}, Lbr/com/corridacerta/Store;->baseRules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object v0

    .line 118
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object v1

    .line 119
    const-string v2, "franchiseKm"

    const/16 v3, 0x5dc

    invoke-interface {v1, v2, v3}, Landroid/content/SharedPreferences;->getInt(Ljava/lang/String;I)I

    move-result v2

    if-lez v2, :cond_0

    .line 120
    invoke-static {p0}, Lbr/com/corridacerta/Store;->weekKm(Landroid/content/Context;)D

    move-result-wide v3

    int-to-double v5, v2

    cmpl-double p0, v3, v5

    if-ltz p0, :cond_0

    const/4 p0, 0x1

    .line 121
    iput-boolean p0, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->overFranchise:Z

    .line 122
    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    const-string p0, "excessPerKm"

    const/high16 v4, 0x3f400000    # 0.75f

    invoke-interface {v1, p0, v4}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result p0

    float-to-double v4, p0

    add-double/2addr v2, v4

    iput-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    .line 123
    iget-wide v2, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    const-string p0, "minAfterFranchise"

    const v4, 0x3fe66666    # 1.8f

    invoke-interface {v1, p0, v4}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result p0

    float-to-double v4, p0

    invoke-static {v2, v3, v4, v5}, Ljava/lang/Math;->max(DD)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    .line 124
    iget-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    iget-wide v3, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    invoke-static {v1, v2, v3, v4}, Ljava/lang/Math;->max(DD)D

    move-result-wide v1

    iput-wide v1, v0, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    :cond_0
    return-object v0
.end method

.method public static save(Landroid/content/Context;)V
    .locals 0

    invoke-static {p0}, Lbr/com/corridacerta/Grava;->depois(Landroid/content/Context;)V

    return-void
.end method

.method public static declared-synchronized saveNow(Landroid/content/Context;)V
    .locals 5

    const-class v0, Lbr/com/corridacerta/Store;

    monitor-enter v0

    .line 237
    :try_start_0
    new-instance v1, Lorg/json/JSONArray;

    invoke-direct {v1}, Lorg/json/JSONArray;-><init>()V

    .line 238
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v2

    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    if-eqz v3, :cond_0

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Lbr/com/corridacerta/core/Offer;

    invoke-static {v3}, Lbr/com/corridacerta/Store;->toJson(Lbr/com/corridacerta/core/Offer;)Lorg/json/JSONObject;

    move-result-object v3

    invoke-virtual {v1, v3}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    goto :goto_0

    .line 239
    :cond_0
    new-instance v2, Ljava/io/File;

    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object v3

    const-string v4, "historico.json.tmp"

    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 240
    new-instance v3, Ljava/io/FileOutputStream;

    invoke-direct {v3, v2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 241
    :try_start_1
    invoke-virtual {v1}, Lorg/json/JSONArray;->toString()Ljava/lang/String;

    move-result-object v1

    sget-object v4, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    invoke-virtual {v1, v4}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    move-result-object v1

    invoke-virtual {v3, v1}, Ljava/io/FileOutputStream;->write([B)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 242
    :try_start_2
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V

    .line 244
    new-instance v1, Ljava/io/File;

    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    move-result-object p0

    const-string v3, "historico.json"

    invoke-direct {v1, p0, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/io/File;->renameTo(Ljava/io/File;)Z
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    goto :goto_2

    :catchall_0
    move-exception p0

    .line 240
    :try_start_3
    invoke-virtual {v3}, Ljava/io/FileOutputStream;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    goto :goto_1

    :catchall_1
    move-exception v1

    :try_start_4
    invoke-virtual {p0, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_1
    throw p0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    :catchall_2
    move-exception p0

    :try_start_5
    monitor-exit v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    throw p0

    .line 247
    :catch_0
    :goto_2
    monitor-exit v0

    return-void
.end method

.method public static saveRules(Landroid/content/Context;Lbr/com/corridacerta/core/Analyzer$Rules;)V
    .locals 2

    .line 160
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    invoke-interface {p0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->kmGreen:D

    double-to-float v0, v0

    .line 161
    const-string v1, "kmGreen"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->kmYellow:D

    double-to-float v0, v0

    const-string v1, "kmYellow"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->hourGreen:D

    double-to-float v0, v0

    .line 162
    const-string v1, "hourGreen"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->hourYellow:D

    double-to-float v0, v0

    const-string v1, "hourYellow"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingGreen:D

    double-to-float v0, v0

    .line 163
    const-string v1, "ratingGreen"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->ratingYellow:D

    double-to-float v0, v0

    const-string v1, "ratingYellow"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->minPrice:D

    double-to-float v0, v0

    .line 164
    const-string v1, "minPrice"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxPickupKm:D

    double-to-float v0, v0

    const-string v1, "maxPickupKm"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->maxTripKm:D

    double-to-float v0, v0

    .line 165
    const-string v1, "maxTripKm"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->costPerKm:D

    double-to-float v0, v0

    const-string v1, "costPerKm"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "stopIsYellow"

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->stopIsYellow:Z

    .line 166
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "newPaxIsYellow"

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->newPaxIsYellow:Z

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "cashIsYellow"

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->cashIsYellow:Z

    .line 167
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    const-string v0, "binary"

    iget-boolean v1, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->binary:Z

    .line 168
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences$Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRidePrice:D

    double-to-float v0, v0

    .line 169
    const-string v1, "smallRidePrice"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->smallRideMinKm:D

    double-to-float v0, v0

    const-string v1, "smallRideMinKm"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRidePrice:D

    double-to-float v0, v0

    .line 170
    const-string v1, "bigRidePrice"

    invoke-interface {p0, v1, v0}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    iget-wide v0, p1, Lbr/com/corridacerta/core/Analyzer$Rules;->bigRideMinKm:D

    double-to-float p1, v0

    const-string v0, "bigRideMinKm"

    invoke-interface {p0, v0, p1}, Landroid/content/SharedPreferences$Editor;->putFloat(Ljava/lang/String;F)Landroid/content/SharedPreferences$Editor;

    move-result-object p0

    .line 171
    invoke-interface {p0}, Landroid/content/SharedPreferences$Editor;->apply()V

    return-void
.end method

.method public static toCsv(Landroid/content/Context;Ljava/util/List;)Ljava/lang/String;
    .locals 12
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "(",
            "Landroid/content/Context;",
            "Ljava/util/List<",
            "Lbr/com/corridacerta/core/Offer;",
            ">;)",
            "Ljava/lang/String;"
        }
    .end annotation

    .line 291
    invoke-static {p0}, Lbr/com/corridacerta/Store;->rules(Landroid/content/Context;)Lbr/com/corridacerta/core/Analyzer$Rules;

    move-result-object p0

    .line 292
    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "\ufeffdata;hora;plataforma;categoria;valor;km_busca;min_busca;km_viagem;min_viagem;rs_km;rs_hora;nota;lucro;semaforo;aceita;origem;destino\n"

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 293
    new-instance v1, Ljava/text/SimpleDateFormat;

    const-string v2, "dd/MM/yyyy;HH:mm"

    sget-object v3, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-direct {v1, v2, v3}, Ljava/text/SimpleDateFormat;-><init>(Ljava/lang/String;Ljava/util/Locale;)V

    .line 294
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object p1

    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_4

    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Lbr/com/corridacerta/core/Offer;

    .line 295
    invoke-static {v2, p0}, Lbr/com/corridacerta/core/Analyzer;->analyze(Lbr/com/corridacerta/core/Offer;Lbr/com/corridacerta/core/Analyzer$Rules;)Lbr/com/corridacerta/core/Analyzer$Result;

    move-result-object v3

    .line 296
    new-instance v4, Ljava/util/Date;

    iget-wide v5, v2, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-direct {v4, v5, v6}, Ljava/util/Date;-><init>(J)V

    invoke-virtual {v1, v4}, Ljava/text/SimpleDateFormat;->format(Ljava/util/Date;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v0, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    const/16 v5, 0x3b

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    .line 297
    invoke-virtual {v2}, Lbr/com/corridacerta/core/Offer;->platformLabel()Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    .line 298
    iget-object v6, v2, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    const-string v7, ""

    if-nez v6, :cond_0

    move-object v6, v7

    goto :goto_1

    :cond_0
    iget-object v6, v2, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    :goto_1
    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->price:D

    const/4 v6, 0x2

    .line 299
    invoke-static {v8, v9, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    const/4 v10, 0x1

    .line 300
    invoke-static {v8, v9, v10}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    const/4 v11, 0x0

    invoke-static {v8, v9, v11}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->tripKm:D

    .line 301
    invoke-static {v8, v9, v10}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->tripMin:D

    invoke-static {v8, v9, v11}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v3, Lbr/com/corridacerta/core/Analyzer$Result;->rsKm:D

    .line 302
    invoke-static {v8, v9, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v3, Lbr/com/corridacerta/core/Analyzer$Result;->rsHour:D

    invoke-static {v8, v9, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v2, Lbr/com/corridacerta/core/Offer;->rating:D

    .line 303
    invoke-static {v8, v9, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v8

    invoke-virtual {v4, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    iget-wide v8, v3, Lbr/com/corridacerta/core/Analyzer$Result;->profit:D

    invoke-static {v8, v9, v6}, Lbr/com/corridacerta/core/Analyzer;->dec(DI)Ljava/lang/String;

    move-result-object v6

    invoke-virtual {v4, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v4

    invoke-virtual {v4, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v4

    .line 304
    invoke-virtual {v3}, Lbr/com/corridacerta/core/Analyzer$Result;->verdictLabel()Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v3

    iget-boolean v4, v2, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v4, :cond_1

    const-string v4, "sim"

    goto :goto_2

    :cond_1
    const-string v4, "n\u00e3o"

    :goto_2
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v3

    .line 305
    iget-object v4, v2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v4

    if-lez v4, :cond_2

    iget-object v4, v2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v4, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v4

    check-cast v4, Ljava/lang/String;

    goto :goto_3

    :cond_2
    move-object v4, v7

    :goto_3
    invoke-static {v4}, Lbr/com/corridacerta/Store;->csv(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    move-result-object v3

    .line 306
    iget-object v4, v2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v4}, Ljava/util/List;->size()I

    move-result v4

    if-le v4, v10, :cond_3

    iget-object v2, v2, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-interface {v2, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object v2

    move-object v7, v2

    check-cast v7, Ljava/lang/String;

    :cond_3
    invoke-static {v7}, Lbr/com/corridacerta/Store;->csv(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const/16 v3, 0xa

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    goto/16 :goto_0

    .line 308
    :cond_4
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

.method static toJson(Lbr/com/corridacerta/core/Offer;)Lorg/json/JSONObject;
    .locals 5
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/lang/Exception;
        }
    .end annotation

    .line 250
    new-instance v0, Lorg/json/JSONObject;

    invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V

    .line 251
    const-string v1, "id"

    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->id:J

    invoke-virtual {v0, v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "pl"

    iget-object v3, p0, Lbr/com/corridacerta/core/Offer;->platform:Ljava/lang/String;

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    iget-object v2, p0, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    if-nez v2, :cond_0

    const-string v2, ""

    goto :goto_0

    :cond_0
    iget-object v2, p0, Lbr/com/corridacerta/core/Offer;->category:Ljava/lang/String;

    :goto_0
    const-string v3, "cat"

    invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "price"

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->price:D

    .line 252
    invoke-virtual {v1, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "pMin"

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->pickupMin:D

    invoke-virtual {v1, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "pKm"

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->pickupKm:D

    invoke-virtual {v1, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "tMin"

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->tripMin:D

    .line 253
    invoke-virtual {v1, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "tKm"

    iget-wide v3, p0, Lbr/com/corridacerta/core/Offer;->tripKm:D

    invoke-virtual {v1, v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    .line 254
    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->rating:D

    invoke-static {v2, v3}, Ljava/lang/Double;->isNaN(D)Z

    move-result v2

    if-eqz v2, :cond_1

    const-wide/high16 v2, -0x4010000000000000L    # -1.0

    goto :goto_1

    :cond_1
    iget-wide v2, p0, Lbr/com/corridacerta/core/Offer;->rating:D

    :goto_1
    const-string v4, "rating"

    invoke-virtual {v1, v4, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "rCount"

    iget v3, p0, Lbr/com/corridacerta/core/Offer;->ratingCount:I

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "stop"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->hasStop:Z

    .line 255
    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "new"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->newPassenger:Z

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "cash"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->cash:Z

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "long"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->longTrip:Z

    .line 256
    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "excl"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->exclusive:Z

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "mkt"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->marketPickup:Z

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "partial"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->partial:Z

    .line 257
    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "acc"

    iget-boolean v3, p0, Lbr/com/corridacerta/core/Offer;->accepted:Z

    invoke-virtual {v1, v2, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    new-instance v2, Lorg/json/JSONArray;

    iget-object p0, p0, Lbr/com/corridacerta/core/Offer;->addresses:Ljava/util/List;

    invoke-direct {v2, p0}, Lorg/json/JSONArray;-><init>(Ljava/util/Collection;)V

    .line 258
    const-string p0, "addr"

    invoke-virtual {v1, p0, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    return-object v0
.end method

.method public static weekKm(Landroid/content/Context;)D
    .locals 10

    .line 107
    invoke-static {}, Lbr/com/corridacerta/Store;->weekStart()J

    move-result-wide v0

    .line 109
    invoke-static {p0}, Lbr/com/corridacerta/Store;->history(Landroid/content/Context;)Ljava/util/List;

    move-result-object v2

    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    move-result-object v2

    const-wide/16 v3, 0x0

    move-wide v5, v3

    :cond_0
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    move-result v7

    if-eqz v7, :cond_1

    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Lbr/com/corridacerta/core/Offer;

    iget-boolean v8, v7, Lbr/com/corridacerta/core/Offer;->accepted:Z

    if-eqz v8, :cond_0

    iget-wide v8, v7, Lbr/com/corridacerta/core/Offer;->id:J

    cmp-long v8, v8, v0

    if-ltz v8, :cond_0

    invoke-virtual {v7}, Lbr/com/corridacerta/core/Offer;->totalKm()D

    move-result-wide v7

    add-double/2addr v5, v7

    goto :goto_0

    .line 110
    :cond_1
    invoke-static {p0}, Lbr/com/corridacerta/Store;->prefs(Landroid/content/Context;)Landroid/content/SharedPreferences;

    move-result-object p0

    .line 111
    const-string v2, "kmAdjWeek"

    const-wide/16 v7, 0x0

    invoke-interface {p0, v2, v7, v8}, Landroid/content/SharedPreferences;->getLong(Ljava/lang/String;J)J

    move-result-wide v7

    cmp-long v0, v7, v0

    if-nez v0, :cond_2

    const-string v0, "kmAdj"

    const/4 v1, 0x0

    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getFloat(Ljava/lang/String;F)F

    move-result p0

    float-to-double v3, p0

    :cond_2
    const-wide v0, 0x3ff2666666666666L    # 1.15

    mul-double/2addr v5, v0

    add-double/2addr v5, v3

    return-wide v5
.end method

.method public static weekStart()J
    .locals 3

    .line 93
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    const/16 v1, 0xb

    const/4 v2, 0x0

    .line 94
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xc

    .line 95
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xd

    .line 96
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    const/16 v1, 0xe

    .line 97
    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->set(II)V

    :goto_0
    const/4 v1, 0x7

    .line 98
    invoke-virtual {v0, v1}, Ljava/util/Calendar;->get(I)I

    move-result v1

    const/4 v2, 0x2

    if-eq v1, v2, :cond_0

    const/4 v1, 0x5

    const/4 v2, -0x1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->add(II)V

    goto :goto_0

    .line 99
    :cond_0
    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v0

    return-wide v0
.end method

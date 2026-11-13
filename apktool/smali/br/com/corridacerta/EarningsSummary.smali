.class public final Lbr/com/corridacerta/EarningsSummary;
.super Ljava/lang/Object;
.source "EarningsSummary.java"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 4
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static carPerKm(Lorg/json/JSONObject;)D
    .locals 6

    .line 33
    const-string v0, "km"

    invoke-virtual {p0, v0}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;)D

    move-result-wide v0

    const-wide/16 v2, 0x0

    cmpl-double v2, v0, v2

    if-lez v2, :cond_0

    const-string v2, "missing_km"

    invoke-virtual {p0, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v2

    if-nez v2, :cond_0

    const-string v2, "cut_periods"

    invoke-virtual {p0, v2}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v2

    if-nez v2, :cond_0

    const-string v2, "car_cents"

    invoke-virtual {p0, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    long-to-double v2, v2

    const-wide/high16 v4, 0x4059000000000000L    # 100.0

    div-double/2addr v2, v4

    div-double/2addr v2, v0

    goto :goto_0

    :cond_0
    const-wide/high16 v2, 0x7ff8000000000000L    # Double.NaN

    :goto_0
    return-wide v2
.end method

.method public static range(Lbr/com/corridacerta/Rota77Finance;Lbr/com/corridacerta/Rota77Ledger;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;
    .locals 31

    .line 6
    move-object/from16 v0, p0

    move-object/from16 v1, p2

    invoke-static/range {p2 .. p2}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-static/range {p3 .. p3}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    invoke-virtual/range {p2 .. p3}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v2

    if-gtz v2, :cond_13

    .line 7
    invoke-virtual/range {p3 .. p4}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v2

    if-lez v2, :cond_0

    move-object/from16 v2, p4

    goto :goto_0

    :cond_0
    move-object/from16 v2, p3

    .line 8
    :goto_0
    new-instance v3, Lorg/json/JSONObject;

    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V

    const-string v13, "reported99_rides"

    const-string v14, "reported_rota_rides"

    const-string v4, "income_cents"

    const-string v5, "fuel_cents"

    const-string v6, "rent_cents"

    const-string v7, "fee_cents"

    const-string v8, "extra_cents"

    const-string v9, "rota_cents"

    const-string v10, "other99_cents"

    const-string v11, "other_income_cents"

    const-string v12, "uber_cents"

    filled-new-array/range {v4 .. v14}, [Ljava/lang/String;

    move-result-object v4

    const/4 v6, 0x0

    :goto_1
    const/16 v9, 0xb

    if-lt v6, v9, :cond_12

    .line 9
    new-instance v6, Lorg/json/JSONArray;

    invoke-direct {v6}, Lorg/json/JSONArray;-><init>()V

    new-instance v10, Ljava/util/HashSet;

    invoke-direct {v10}, Ljava/util/HashSet;-><init>()V

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Finance;->snapshot()Lorg/json/JSONObject;

    move-result-object v11

    const-string v12, "start_day"

    invoke-virtual {v11, v12}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v11

    .line 10
    move-object v14, v1

    const/4 v5, 0x0

    const-wide/16 v7, 0x0

    const/4 v9, 0x0

    const/4 v12, 0x0

    const/4 v13, 0x0

    const/4 v15, 0x0

    :goto_2
    invoke-virtual {v14, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v20

    move-object/from16 v21, v4

    const-string v4, "km"

    move-object/from16 v22, v11

    const-string v11, "days"

    move-object/from16 v23, v10

    if-lez v20, :cond_8

    .line 18
    invoke-virtual/range {p1 .. p1}, Lbr/com/corridacerta/Rota77Ledger;->snapshot()Lorg/json/JSONObject;

    move-result-object v0

    const-string v14, "offers"

    invoke-virtual {v0, v14}, Lorg/json/JSONObject;->getJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v0

    const/4 v10, 0x0

    const/4 v14, 0x0

    const/4 v15, 0x0

    :goto_3
    move-object/from16 v24, v6

    invoke-virtual {v0}, Lorg/json/JSONArray;->length()I

    move-result v6

    if-lt v14, v6, :cond_1

    .line 19
    const-string v0, "fuel_cents"

    invoke-virtual {v3, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v16

    const-string v6, "rent_cents"

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v18

    add-long v16, v16, v18

    const-string v14, "fee_cents"

    invoke-virtual {v3, v14}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v18

    add-long v16, v16, v18

    const-string v14, "extra_cents"

    invoke-virtual {v3, v14}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v18

    move/from16 v21, v15

    add-long v14, v16, v18

    .line 20
    move/from16 v16, v10

    const-string v10, "from"

    invoke-virtual {v3, v10, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v10, "to"

    invoke-virtual {v1, v10, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v1, v11, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "missing_days"

    invoke-virtual {v1, v2, v12}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "missing_km"

    invoke-virtual {v1, v2, v13}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "cut_periods"

    invoke-virtual {v1, v2, v9}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v1, v4, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;D)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "cost_cents"

    invoke-virtual {v1, v2, v14, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "income_cents"

    invoke-virtual {v3, v2}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    sub-long/2addr v4, v14

    const-string v2, "balance_cents"

    invoke-virtual {v1, v2, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v3, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v4

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v2

    add-long/2addr v4, v2

    const-string v0, "car_cents"

    invoke-virtual {v1, v0, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "finished"

    move/from16 v6, v21

    invoke-virtual {v0, v1, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "pending"

    move/from16 v10, v16

    invoke-virtual {v0, v1, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v0

    const-string v1, "rows"

    move-object/from16 v15, v24

    invoke-virtual {v0, v1, v15}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v0

    return-object v0

    .line 18
    :cond_1
    move v6, v15

    move-object/from16 v15, v24

    invoke-virtual {v0, v14}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v15

    move-object/from16 p0, v0

    const-string v0, "state"

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    move-object/from16 v25, v3

    const-string v3, "cancelada"

    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_2

    move-wide/from16 v26, v7

    goto :goto_5

    :cond_2
    const-string v0, "completed_at"

    move-wide/from16 v26, v7

    invoke-virtual {v15, v0}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    const-string v0, "finished_at"

    invoke-virtual {v15, v0, v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v7

    const-wide/16 v16, 0x0

    cmp-long v0, v7, v16

    if-lez v0, :cond_3

    const/4 v0, 0x1

    goto :goto_4

    :cond_3
    const/4 v0, 0x0

    :goto_4
    const-string v3, "confirmed_at"

    if-nez v0, :cond_4

    const-string v7, "first_seen"

    invoke-virtual {v15, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v7

    invoke-virtual {v15, v3, v7, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v7

    :cond_4
    invoke-static {v7, v8}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v7

    invoke-virtual {v7, v1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v8

    if-ltz v8, :cond_7

    invoke-virtual {v7, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v7

    if-lez v7, :cond_5

    goto :goto_5

    :cond_5
    if-eqz v0, :cond_6

    add-int/lit8 v15, v6, 0x1

    goto :goto_6

    :cond_6
    invoke-virtual {v15, v3}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_7

    add-int/lit8 v10, v10, 0x1

    :cond_7
    :goto_5
    move v15, v6

    :goto_6
    add-int/lit8 v14, v14, 0x1

    move-object/from16 v0, p0

    move-object/from16 v6, v24

    move-object/from16 v3, v25

    move-wide/from16 v7, v26

    goto/16 :goto_3

    .line 11
    :cond_8
    move-object/from16 v25, v3

    move-object v3, v6

    move-wide/from16 v26, v7

    const/4 v6, 0x1

    add-int/2addr v15, v6

    const/16 v6, 0xe4c

    if-gt v15, v6, :cond_11

    .line 12
    invoke-virtual {v0, v14}, Lbr/com/corridacerta/Rota77Finance;->covering(Ljava/lang/String;)Lorg/json/JSONObject;

    move-result-object v6

    .line 13
    const-string v7, "label"

    if-eqz v6, :cond_c

    const-string v8, "id"

    invoke-virtual {v6, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    move-object/from16 v10, v23

    invoke-interface {v10, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    move-result v8

    if-nez v8, :cond_9

    move-object/from16 v28, v2

    move-object/from16 v23, v10

    move/from16 v24, v15

    move-object/from16 v1, v22

    goto/16 :goto_8

    :cond_9
    const-string v8, "start"

    move-object/from16 v23, v10

    invoke-virtual {v6, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v10, v1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v10

    const-string v1, " a "

    move/from16 v24, v15

    const-string v15, "end"

    if-ltz v10, :cond_b

    invoke-virtual {v6, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    invoke-virtual {v10, v2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v10

    if-lez v10, :cond_a

    move-object/from16 v28, v2

    goto :goto_7

    .line 14
    :cond_a
    new-instance v10, Lorg/json/JSONObject;

    move-object/from16 v28, v2

    invoke-virtual {v6}, Lorg/json/JSONObject;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {v10, v2}, Lorg/json/JSONObject;-><init>(Ljava/lang/String;)V

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-virtual {v6, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v8

    invoke-direct {v2, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v6, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v10, v7, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    invoke-virtual {v6, v11}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v1

    add-int/2addr v5, v1

    .line 15
    move-object/from16 v2, p1

    move-object/from16 v1, v22

    goto :goto_9

    .line 13
    :cond_b
    move-object/from16 v28, v2

    :goto_7
    add-int/lit8 v9, v9, 0x1

    new-instance v2, Lorg/json/JSONObject;

    invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V

    new-instance v4, Ljava/lang/StringBuilder;

    invoke-virtual {v6, v8}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v8

    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v8

    invoke-direct {v4, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v6, v15}, Lorg/json/JSONObject;->getString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v4

    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-virtual {v2, v7, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    move-result-object v1

    const-string v2, "cut"

    const/4 v4, 0x1

    invoke-virtual {v1, v2, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

    move-result-object v1

    invoke-virtual {v3, v1}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    move-object/from16 v2, p1

    move-object/from16 v1, v22

    const-wide/16 v7, 0x0

    goto :goto_b

    .line 15
    :cond_c
    move-object/from16 v28, v2

    move/from16 v24, v15

    move-object/from16 v1, v22

    invoke-virtual {v14, v1}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v2

    if-gez v2, :cond_d

    .line 10
    :goto_8
    move-object/from16 v2, p1

    const-wide/16 v7, 0x0

    goto :goto_b

    .line 15
    :cond_d
    move-object/from16 v2, p1

    invoke-virtual {v0, v14, v2}, Lbr/com/corridacerta/Rota77Finance;->day(Ljava/lang/String;Lbr/com/corridacerta/Rota77Ledger;)Lorg/json/JSONObject;

    move-result-object v10

    invoke-virtual {v10, v7, v14}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    add-int/lit8 v5, v5, 0x1

    const-string v6, "saved"

    invoke-virtual {v10, v6}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v6

    if-nez v6, :cond_e

    add-int/lit8 v12, v12, 0x1

    :cond_e
    const-string v6, "km_known"

    invoke-virtual {v10, v6}, Lorg/json/JSONObject;->optBoolean(Ljava/lang/String;)Z

    move-result v6

    if-nez v6, :cond_f

    add-int/lit8 v13, v13, 0x1

    .line 16
    :cond_f
    :goto_9
    const/4 v6, 0x0

    :goto_a
    const/16 v7, 0xb

    if-lt v6, v7, :cond_10

    const-wide/16 v7, 0x0

    invoke-virtual {v10, v4, v7, v8}, Lorg/json/JSONObject;->optDouble(Ljava/lang/String;D)D

    move-result-wide v15

    add-double v15, v26, v15

    invoke-virtual {v3, v10}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    move-wide/from16 v26, v15

    .line 10
    :goto_b
    invoke-static {v14}, Lbr/com/corridacerta/Rota77Finance;->next(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v14

    move-object v11, v1

    move-object v6, v3

    move-object/from16 v4, v21

    move-object/from16 v10, v23

    move/from16 v15, v24

    move-object/from16 v3, v25

    move-wide/from16 v7, v26

    move-object/from16 v2, v28

    move-object/from16 v1, p2

    goto/16 :goto_2

    .line 16
    :cond_10
    const-wide/16 v7, 0x0

    aget-object v11, v21, v6

    move-object/from16 v15, v25

    invoke-virtual {v15, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v16

    invoke-virtual {v10, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v29

    add-long v7, v16, v29

    invoke-virtual {v15, v11, v7, v8}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    add-int/lit8 v6, v6, 0x1

    goto :goto_a

    .line 11
    :cond_11
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "Escolhe um per\u00edodo de at\u00e9 10 anos."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0

    .line 8
    :cond_12
    move-object/from16 v28, v2

    move-object v15, v3

    move-object/from16 v21, v4

    move-object/from16 v2, p1

    aget-object v1, v21, v6

    const-wide/16 v3, 0x0

    invoke-virtual {v15, v1, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    add-int/lit8 v6, v6, 0x1

    move-object/from16 v1, p2

    move-object v3, v15

    move-object/from16 v4, v21

    move-object/from16 v2, v28

    goto/16 :goto_1

    .line 6
    :cond_13
    new-instance v0, Ljava/lang/IllegalArgumentException;

    const-string v1, "A data inicial deve vir antes da final."

    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    throw v0
.end method

.method public static timeBands(Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONArray;
    .locals 19

    .line 25
    new-instance v0, Lorg/json/JSONArray;

    invoke-direct {v0}, Lorg/json/JSONArray;-><init>()V

    const/4 v1, 0x0

    move v2, v1

    :goto_0
    const/16 v3, 0x8

    const-string v4, "estimated"

    const-string v5, "rides"

    const-wide/16 v6, 0x0

    const-string v8, "income_cents"

    if-lt v2, v3, :cond_9

    .line 26
    const-string v2, "offers"

    move-object/from16 v3, p0

    invoke-virtual {v3, v2}, Lorg/json/JSONObject;->optJSONArray(Ljava/lang/String;)Lorg/json/JSONArray;

    move-result-object v9

    if-nez v9, :cond_0

    return-object v0

    .line 27
    :cond_0
    move v2, v1

    :goto_1
    invoke-virtual {v9}, Lorg/json/JSONArray;->length()I

    move-result v3

    if-lt v2, v3, :cond_1

    .line 31
    return-object v0

    .line 27
    :cond_1
    invoke-virtual {v9, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v10, "state"

    invoke-virtual {v3, v10}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v10

    const-string v11, "cancelada"

    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v10

    if-nez v10, :cond_8

    const-string v10, "completed_at"

    invoke-virtual {v3, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v10

    const-string v12, "finished_at"

    invoke-virtual {v3, v12, v10, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v10

    cmp-long v10, v10, v6

    if-gtz v10, :cond_2

    move-object/from16 v13, p1

    move-object/from16 v14, p2

    goto/16 :goto_3

    .line 28
    :cond_2
    const-string v10, "first_seen"

    invoke-virtual {v3, v10}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v10

    cmp-long v12, v10, v6

    if-gtz v12, :cond_3

    move-object/from16 v13, p1

    move-object/from16 v14, p2

    goto/16 :goto_3

    :cond_3
    invoke-static {v10, v11}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object v12

    move-object/from16 v13, p1

    invoke-virtual {v12, v13}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v14

    if-ltz v14, :cond_7

    move-object/from16 v14, p2

    invoke-virtual {v12, v14}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v12

    if-lez v12, :cond_4

    goto :goto_3

    .line 29
    :cond_4
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v12

    invoke-virtual {v12, v10, v11}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const/16 v10, 0xb

    invoke-virtual {v12, v10}, Ljava/util/Calendar;->get(I)I

    move-result v10

    const-string v11, "history_time"

    invoke-virtual {v3, v11}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v11

    const-string v12, "(?:[01][0-9]|2[0-3]):[0-5][0-9]"

    invoke-virtual {v11, v12}, Ljava/lang/String;->matches(Ljava/lang/String;)Z

    move-result v12

    if-eqz v12, :cond_5

    const/4 v10, 0x2

    invoke-virtual {v11, v1, v10}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v10

    invoke-static {v10}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    move-result v10

    .line 30
    :cond_5
    div-int/lit8 v10, v10, 0x3

    invoke-virtual {v0, v10}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v10

    const-string v11, "paid_cents"

    invoke-virtual {v3, v11}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z

    move-result v12

    if-eqz v12, :cond_6

    invoke-virtual {v3, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v15

    move-wide v6, v15

    goto :goto_2

    :cond_6
    const-string v11, "price_cents"

    invoke-virtual {v3, v11}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v6

    const-string v11, "proposed_cents"

    invoke-virtual {v3, v11, v6, v7}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;J)J

    move-result-wide v6

    :goto_2
    invoke-virtual {v10, v8}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v17

    add-long v6, v17, v6

    invoke-virtual {v10, v8, v6, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v3

    invoke-virtual {v10, v5}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v6

    add-int/lit8 v6, v6, 0x1

    invoke-virtual {v3, v5, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v3

    invoke-virtual {v10, v4}, Lorg/json/JSONObject;->optInt(Ljava/lang/String;)I

    move-result v6

    xor-int/lit8 v7, v12, 0x1

    add-int/2addr v6, v7

    invoke-virtual {v3, v4, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    goto :goto_3

    .line 28
    :cond_7
    move-object/from16 v14, p2

    goto :goto_3

    .line 27
    :cond_8
    move-object/from16 v13, p1

    move-object/from16 v14, p2

    :goto_3
    add-int/lit8 v2, v2, 0x1

    const-wide/16 v6, 0x0

    goto/16 :goto_1

    .line 25
    :cond_9
    move-object/from16 v3, p0

    move-object/from16 v13, p1

    move-object/from16 v14, p2

    new-instance v6, Lorg/json/JSONObject;

    invoke-direct {v6}, Lorg/json/JSONObject;-><init>()V

    mul-int/lit8 v7, v2, 0x3

    const-string v9, "hour"

    invoke-virtual {v6, v9, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v6

    const-wide/16 v9, 0x0

    invoke-virtual {v6, v8, v9, v10}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;

    move-result-object v6

    invoke-virtual {v6, v5, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v5

    invoke-virtual {v5, v4, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    move-result-object v4

    invoke-virtual {v0, v4}, Lorg/json/JSONArray;->put(Ljava/lang/Object;)Lorg/json/JSONArray;

    add-int/lit8 v2, v2, 0x1

    goto/16 :goto_0
.end method

.method public static window(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)[Ljava/lang/String;
    .locals 4

    .line 22
    invoke-static {}, Ljava/util/Calendar;->getInstance()Ljava/util/Calendar;

    move-result-object v0

    invoke-static {p1}, Lbr/com/corridacerta/Rota77Finance;->time(Ljava/lang/String;)J

    move-result-wide v1

    invoke-virtual {v0, v1, v2}, Ljava/util/Calendar;->setTimeInMillis(J)V

    const-string v1, "week"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    const/4 v2, 0x5

    if-eqz v1, :cond_0

    const/4 p0, 0x7

    invoke-virtual {v0, p0}, Ljava/util/Calendar;->get(I)I

    move-result p1

    add-int/2addr p1, v2

    rem-int/2addr p1, p0

    neg-int p0, p1

    invoke-virtual {v0, v2, p0}, Ljava/util/Calendar;->add(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide p0

    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p1

    const/4 p0, 0x6

    invoke-virtual {v0, v2, p0}, Ljava/util/Calendar;->add(II)V

    :goto_0
    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide v0

    invoke-static {v0, v1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p0

    move-object v3, p1

    move-object p1, p0

    move-object p0, v3

    goto :goto_1

    :cond_0
    const-string v1, "today"

    invoke-virtual {v1, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p0

    if-eqz p0, :cond_1

    move-object p0, p1

    goto :goto_1

    :cond_1
    const/4 p0, 0x1

    invoke-virtual {v0, v2, p0}, Ljava/util/Calendar;->set(II)V

    invoke-virtual {v0}, Ljava/util/Calendar;->getTimeInMillis()J

    move-result-wide p0

    invoke-static {p0, p1}, Lbr/com/corridacerta/Rota77Ledger;->day(J)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v0, v2}, Ljava/util/Calendar;->getActualMaximum(I)I

    move-result p0

    invoke-virtual {v0, v2, p0}, Ljava/util/Calendar;->set(II)V

    goto :goto_0

    :goto_1
    invoke-virtual {p1, p2}, Ljava/lang/String;->compareTo(Ljava/lang/String;)I

    move-result v0

    if-lez v0, :cond_2

    goto :goto_2

    :cond_2
    move-object p2, p1

    :goto_2
    filled-new-array {p0, p2}, [Ljava/lang/String;

    move-result-object p0

    return-object p0
.end method

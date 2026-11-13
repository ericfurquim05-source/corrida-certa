.class final Lbr/com/corridacerta/Rota77Dashboard$BarChart;
.super Landroid/view/View;
.source "Rota77Dashboard.java"


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Lbr/com/corridacerta/Rota77Dashboard;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x12
    name = "BarChart"
.end annotation


# instance fields
.field private final bars:Lorg/json/JSONArray;

.field private final paint:Landroid/graphics/Paint;

.field final synthetic this$0:Lbr/com/corridacerta/Rota77Dashboard;


# direct methods
.method constructor <init>(Lbr/com/corridacerta/Rota77Dashboard;Lorg/json/JSONArray;)V
    .locals 5

    .line 77
    iput-object p1, p0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    new-instance v0, Landroid/graphics/Paint;

    const/4 v1, 0x3

    invoke-direct {v0, v1}, Landroid/graphics/Paint;-><init>(I)V

    iput-object v0, p0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    iput-object p2, p0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->bars:Lorg/json/JSONArray;

    new-instance v0, Ljava/lang/StringBuilder;

    const-string v1, "Gr\u00e1fico de ganhos. "

    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const/4 v1, 0x0

    :goto_0
    invoke-virtual {p2}, Lorg/json/JSONArray;->length()I

    move-result v2

    if-lt v1, v2, :cond_0

    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->setContentDescription(Ljava/lang/CharSequence;)V

    const/4 p1, 0x1

    invoke-virtual {p0, p1}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->setImportantForAccessibility(I)V

    return-void

    :cond_0
    invoke-virtual {p2, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v2

    const-string v3, "label"

    invoke-virtual {v2, v3}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ": "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {p2, v1}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    const-string v4, "cents"

    invoke-virtual {v3, v4}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    invoke-static {p1, v3, v4}, Lbr/com/corridacerta/Rota77Dashboard;->access$0(Lbr/com/corridacerta/Rota77Dashboard;J)Ljava/lang/String;

    move-result-object v3

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ". "

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    add-int/lit8 v1, v1, 0x1

    goto :goto_0
.end method


# virtual methods
.method protected onDraw(Landroid/graphics/Canvas;)V
    .locals 23

    .line 78
    move-object/from16 v0, p0

    invoke-super/range {p0 .. p1}, Landroid/view/View;->onDraw(Landroid/graphics/Canvas;)V

    iget-object v1, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->bars:Lorg/json/JSONArray;

    invoke-virtual {v1}, Lorg/json/JSONArray;->length()I

    move-result v1

    if-nez v1, :cond_0

    return-void

    :cond_0
    const/4 v2, 0x0

    const-wide/16 v3, 0x1

    move v5, v2

    :goto_0
    const-string v6, "cents"

    if-lt v5, v1, :cond_7

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->getWidth()I

    move-result v5

    int-to-float v5, v5

    int-to-float v7, v1

    div-float v7, v5, v7

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->getHeight()I

    move-result v5

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v9, 0x41d00000    # 26.0f

    invoke-static {v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    sub-int/2addr v5, v8

    int-to-float v5, v5

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v9, 0x41400000    # 12.0f

    invoke-static {v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    int-to-float v8, v8

    sub-float v16, v5, v8

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    const v15, -0xcaafa2

    invoke-virtual {v8, v15}, Landroid/graphics/Paint;->setColor(I)V

    invoke-virtual/range {p0 .. p0}, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->getWidth()I

    move-result v8

    int-to-float v11, v8

    iget-object v13, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    const/4 v9, 0x0

    move-object/from16 v8, p1

    move v10, v5

    move v12, v5

    invoke-virtual/range {v8 .. v13}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    :goto_1
    if-lt v2, v1, :cond_1

    return-void

    :cond_1
    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->bars:Lorg/json/JSONArray;

    invoke-virtual {v8, v2}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v14

    invoke-virtual {v14, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v8

    const-wide/16 v10, 0x0

    cmp-long v10, v8, v10

    const/high16 v11, 0x40800000    # 4.0f

    if-nez v10, :cond_2

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v9, 0x40000000    # 2.0f

    invoke-static {v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    int-to-float v8, v8

    goto :goto_2

    :cond_2
    iget-object v12, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    invoke-static {v12, v11}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v12

    int-to-float v12, v12

    long-to-float v8, v8

    mul-float v8, v8, v16

    long-to-float v9, v3

    div-float/2addr v8, v9

    invoke-static {v12, v8}, Ljava/lang/Math;->max(FF)F

    move-result v8

    :goto_2
    int-to-float v13, v2

    mul-float v9, v13, v7

    const v12, 0x3e6b851f    # 0.23f

    mul-float/2addr v12, v7

    add-float/2addr v9, v12

    add-int/lit8 v11, v2, 0x1

    int-to-float v15, v11

    mul-float/2addr v15, v7

    sub-float v12, v15, v12

    iget-object v15, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    if-nez v10, :cond_3

    const v10, -0xcaafa2

    goto :goto_3

    :cond_3
    const v10, -0xd72c65

    :goto_3
    invoke-virtual {v15, v10}, Landroid/graphics/Paint;->setColor(I)V

    sub-float v10, v5, v8

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v15, 0x40800000    # 4.0f

    invoke-static {v8, v15}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    int-to-float v8, v8

    move/from16 v17, v8

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    invoke-static {v8, v15}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    int-to-float v15, v8

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    move-object/from16 v18, v8

    move-object/from16 v8, p1

    move/from16 v19, v11

    move v11, v12

    move v12, v5

    move/from16 v20, v13

    move/from16 v13, v17

    move-wide/from16 v21, v3

    move-object v3, v14

    move v14, v15

    const v4, -0xcaafa2

    move-object/from16 v15, v18

    invoke-virtual/range {v8 .. v15}, Landroid/graphics/Canvas;->drawRoundRect(FFFFFFLandroid/graphics/Paint;)V

    const/4 v8, 0x7

    if-le v1, v8, :cond_5

    rem-int/lit8 v9, v2, 0x2

    if-eqz v9, :cond_5

    add-int/lit8 v9, v1, -0x1

    if-ne v2, v9, :cond_4

    goto :goto_4

    :cond_4
    move-object/from16 v9, p1

    goto :goto_5

    :cond_5
    :goto_4
    const-string v2, "label"

    invoke-virtual {v3, v2}, Lorg/json/JSONObject;->optString(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/String;->length()I

    move-result v3

    const/16 v9, 0xa

    if-lt v3, v9, :cond_6

    new-instance v3, Ljava/lang/StringBuilder;

    const/16 v10, 0x8

    invoke-virtual {v2, v10, v9}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v9

    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    move-result-object v9

    invoke-direct {v3, v9}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    const-string v9, "/"

    invoke-virtual {v3, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v3

    const/4 v9, 0x5

    invoke-virtual {v2, v9, v8}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    move-result-object v2

    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    :cond_6
    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v9, 0x41100000    # 9.0f

    invoke-static {v8, v9}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v8

    int-to-float v8, v8

    invoke-virtual {v3, v8}, Landroid/graphics/Paint;->setTextSize(F)V

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    sget-object v8, Landroid/graphics/Paint$Align;->CENTER:Landroid/graphics/Paint$Align;

    invoke-virtual {v3, v8}, Landroid/graphics/Paint;->setTextAlign(Landroid/graphics/Paint$Align;)V

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    const v8, -0x3b2923

    invoke-virtual {v3, v8}, Landroid/graphics/Paint;->setColor(I)V

    const/high16 v3, 0x3f000000    # 0.5f

    add-float v13, v20, v3

    mul-float/2addr v13, v7

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->this$0:Lbr/com/corridacerta/Rota77Dashboard;

    const/high16 v8, 0x41900000    # 18.0f

    invoke-static {v3, v8}, Lbr/com/corridacerta/Rota77Dashboard;->access$1(Lbr/com/corridacerta/Rota77Dashboard;F)I

    move-result v3

    int-to-float v3, v3

    add-float/2addr v3, v5

    iget-object v8, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->paint:Landroid/graphics/Paint;

    move-object/from16 v9, p1

    invoke-virtual {v9, v2, v13, v3, v8}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    :goto_5
    move v15, v4

    move/from16 v2, v19

    move-wide/from16 v3, v21

    goto/16 :goto_1

    :cond_7
    move-object/from16 v9, p1

    move-wide/from16 v21, v3

    iget-object v3, v0, Lbr/com/corridacerta/Rota77Dashboard$BarChart;->bars:Lorg/json/JSONArray;

    invoke-virtual {v3, v5}, Lorg/json/JSONArray;->getJSONObject(I)Lorg/json/JSONObject;

    move-result-object v3

    invoke-virtual {v3, v6}, Lorg/json/JSONObject;->optLong(Ljava/lang/String;)J

    move-result-wide v3

    move-wide/from16 v6, v21

    invoke-static {v6, v7, v3, v4}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v3

    add-int/lit8 v5, v5, 0x1

    goto/16 :goto_0
.end method

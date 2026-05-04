# ToDo App (Android)

実用性とコードの保守性を重視したToDo管理アプリケーションです。

## 📸 動作デモ

[Screen_recording_20260504_160055.webm](https://github.com/user-attachments/assets/bbf0fcd6-51c6-48f7-a8af-509b2b4d630c)

## 🚀 主な機能
- **タスク管理**: 新規作成、編集、削除。
- **状態管理**: チェックボックスによる完了・未完了の切り替え。
- **表示フィルタ**: 「すべて」「完了」「未完了」の動的な絞り込み表示。
- **データ永続化**: アプリを終了してもタスク内容が保持される仕様。

## 🛠 技術スタック
採用選考時に技術的理解度を示すため、以下のスタックで構成しています。
- **Language**: Kotlin
- **UI**: View System (XML), Material 3, ViewBinding
- **Architecture**: Repository Pattern
- **Database**: Room (SQLiteベースの永続化)
- **Lifecycle**: ViewModel (lifecycleScopeによる非同期処理)
- **UI Components**: RecyclerView, CoordinatorLayout, FloatingActionButton

## 💡 こだわったポイント / 学習したこと
- **Repositoryパターンの採用**: データ操作（Room）とUIロジックを分離させ、メンテナンス性の高い設計を意識しました。
- **デバッグ経験**: フィルタリング機能の実装において、ViewのID参照ミスによるNullPointerExceptionをデバッグし、ViewBindingの安全性やLogcatを用いた原因特定の手法を深く学びました。
- **UIの整合性**: ユーザーが操作した際の不整合を防ぐため、チェック状態の変更時に即座にデータベースへ反映し、リストを再描画するフローを構築しました。

## 🏃‍♂️ 実行方法
1. このリポジトリをクローンします。
2. Android Studio (Ladybug 2024.2.1 以降) で開きます。
3. エミュレータまたは実機で実行してください。

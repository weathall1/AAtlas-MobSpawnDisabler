# xAntiMobs 開發進度與測試指南 (v1.1.0)

## 📌 目前開發進度
插件已從基礎版本進化為 **Production-Ready（生產環境就緒）** 等級，完成了以下核心優化：
- [x] **多端儲存支援**：YAML, SQLite, MySQL (含 HikariCP 連接池)。
- [x] **完全異步 IO**：數據加載與儲存均不阻塞伺服器主執行緒。
- [x] **效能極致優化**：
    - 使用 `AtomicInteger` 實作 $O(1)$ 的 Early Exit，若無玩家開啟功能則不進行距離計算。
    - 預計算 `radiusSquared` 減少平方根運算開銷。
- [x] **功能擴展**：支援 SpawnReason 過濾（如排除生怪磚）、Action Bar 訊息提示。
- [x] **專業標準**：整合 bStats 統計、PlaceholderAPI 支持、全自動 Tab 補全、動態指令別名。

---

## 🧪 建議測試項目 (下次測試重點)

### 1. 數據可靠性與異步測試
- [ ] **MySQL 同步**：在開啟 MySQL 模式下，確認玩家 `toggle` 後資料庫有即時更新。
- [ ] **異步加載**：模擬網路延遲，確認玩家登入時不會導致伺服器卡頓 (TPS 穩定)。
- [ ] **伺服器關閉測試**：執行 `/stop`，確認所有緩存中的玩家數據皆有正確回寫至資料庫。

### 2. 生成邏輯與過濾測試
- [ ] **半徑驗證**：在 `config.yml` 調整 `radius`，確認怪物是否在邊界處正確被阻擋。
- [ ] **SpawnReason 過濾**：確認生怪磚 (SPAWNER) 產生的怪物**不會**被阻擋（若設定檔中已排除）。
- [ ] **黑名單世界**：確認在 `disabled_worlds` 中功能完全失效。

### 3. 使用者介面 (UX/UI)
- [ ] **Action Bar 顯示**：在 `config.yml` 切換 `message-type` 為 `ACTION_BAR`，確認切換時螢幕上方有顯示。
- [ ] **指令補全**：輸入 `/am ` 後按 Tab，確認能根據權限自動顯示 `toggle` 或 `reload`。 (Missing:toggle.on/off)
  
### 4. 外部整合
- [ ] **PAPI 佔位符**：使用 `%xantimobs_enabled%` 確認顯示正確。
- [ ] **bStats 控管**：在 `config.yml` 關閉 `bstats`，確認控制台不再輸出 bStats 初始化訊息。

---

## 🛠️ Build 指令提醒
請務必使用以下指令構建，並取用 `target/xantimobs-1.1.0.jar` (非 original)：
```powershell
mvn clean package
```

**作者：** weathall1
**版本：** 1.1.0-RELEASE

const DEFAULT_SQL = `SELECT a.customer_id, SUM(t.amount) AS total_credit
FROM accounts a
JOIN account_transactions t ON t.account_id = a.id
WHERE t.txn_type = 'CREDIT'
GROUP BY a.customer_id`;

function showMsg(el, text, ok) {
  el.textContent = text;
  el.className = "msg visible " + (ok ? "ok" : "err");
}

function hideMsg(el) {
  el.className = "msg";
  el.textContent = "";
}

document.getElementById("btn-load-sample").addEventListener("click", async () => {
  const msg = document.getElementById("ingest-msg");
  hideMsg(msg);
  try {
    const r = await fetch("/api/demo/sample");
    if (!r.ok) throw new Error(await r.text());
    const text = await r.text();
    document.getElementById("json-input").value = text;
    showMsg(msg, "已加载一条随机 JSON（每次不同）", true);
  } catch (e) {
    showMsg(msg, "加载样例失败: " + e.message, false);
  }
});

document.getElementById("btn-publish-kafka").addEventListener("click", async () => {
  const msg = document.getElementById("ingest-msg");
  hideMsg(msg);
  try {
    const r = await fetch("/api/demo/publish-to-kafka", { method: "POST" });
    const text = await r.text();
    let data;
    try {
      data = JSON.parse(text);
    } catch {
      showMsg(msg, "响应异常: " + text, false);
      return;
    }
    if (!r.ok) {
      showMsg(msg, data.message || text, false);
      return;
    }
    showMsg(msg, data.message || "已请求发送；若 Broker 未启动请查看日志", true);
  } catch (e) {
    showMsg(msg, "请求失败: " + e.message, false);
  }
});

document.getElementById("btn-ingest").addEventListener("click", async () => {
  const msg = document.getElementById("ingest-msg");
  hideMsg(msg);
  const raw = document.getElementById("json-input").value.trim();
  if (!raw) {
    showMsg(msg, "请先粘贴或加载 JSON", false);
    return;
  }
  let body;
  try {
    body = JSON.parse(raw);
  } catch (e) {
    showMsg(msg, "JSON 无效: " + e.message, false);
    return;
  }
  try {
    const r = await fetch("/api/demo/ingest", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    const text = await r.text();
    let data;
    try {
      data = JSON.parse(text);
    } catch {
      showMsg(msg, "入库失败: " + text, false);
      return;
    }
    if (!r.ok || !data.ok) {
      showMsg(msg, data.message || text, false);
      return;
    }
    showMsg(msg, data.message || "OK", true);
  } catch (e) {
    showMsg(msg, "请求失败: " + e.message, false);
  }
});

document.getElementById("sql-input").value = DEFAULT_SQL;

document.getElementById("btn-query").addEventListener("click", async () => {
  const msg = document.getElementById("sql-msg");
  const wrap = document.getElementById("result-wrap");
  const table = document.getElementById("result-table");
  hideMsg(msg);
  wrap.style.display = "none";
  table.innerHTML = "";

  const sql = document.getElementById("sql-input").value.trim();
  if (!sql) {
    showMsg(msg, "请输入 SQL", false);
    return;
  }

  try {
    const r = await fetch("/api/demo/query", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ sql }),
    });
    const text = await r.text();
    if (!r.ok) {
      showMsg(msg, text || "查询失败", false);
      return;
    }
    const data = JSON.parse(text);
    const cols = data.columns || [];
    const rows = data.rows || [];

    const thead = document.createElement("thead");
    const trh = document.createElement("tr");
    for (const c of cols) {
      const th = document.createElement("th");
      th.textContent = c;
      trh.appendChild(th);
    }
    thead.appendChild(trh);

    const tbody = document.createElement("tbody");
    for (const row of rows) {
      const tr = document.createElement("tr");
      for (const c of cols) {
        const td = document.createElement("td");
        const v = row[c];
        td.textContent = v === null || v === undefined ? "" : String(v);
        tr.appendChild(td);
      }
      tbody.appendChild(tr);
    }

    table.appendChild(thead);
    table.appendChild(tbody);
    wrap.style.display = "block";
    showMsg(msg, "共 " + rows.length + " 行", true);
  } catch (e) {
    showMsg(msg, "请求失败: " + e.message, false);
  }
});

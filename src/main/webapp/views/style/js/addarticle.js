
let editor = document.getElementById("editor");

function addText() {
    let div = document.createElement("div");
    div.className = "block";
    div.draggable = true;

    div.innerHTML = `
        <span class="remove" onclick="this.parentElement.remove()">✖</span>
        <textarea placeholder="Nhập nội dung..."></textarea>
    `;

    enableDrag(div);
    editor.appendChild(div);
}

function addImage() {
    let div = document.createElement("div");
    div.className = "block";
    div.draggable = true;

    div.innerHTML = `
        <span class="remove" onclick="this.parentElement.remove()">✖</span>

        <input type="file" accept="image/*" onchange="previewImage(this)">

        <img style="display:none; margin-top:10px">

        <input type="text"
               class="img-desc"
               placeholder="Nhập mô tả hình ảnh..."
               style="width:100%; margin-top:8px;">
    `;

    enableDrag(div);
    editor.appendChild(div);
}


function previewImage(input) {
    let img = input.nextElementSibling;
    let file = input.files[0];

    if (file) {
        let reader = new FileReader();
        reader.onload = e => {
            img.src = e.target.result;
            img.style.display = "block";
        };
        reader.readAsDataURL(file);
    }
}

/* Drag & Drop */
let dragged;

function enableDrag(el) {
    el.addEventListener("dragstart", e => dragged = el);
    el.addEventListener("dragover", e => e.preventDefault());
    el.addEventListener("drop", e => {
        e.preventDefault();
        if (dragged !== el) {
            editor.insertBefore(dragged, el);
        }
    });
}

/* Chuẩn bị data gửi về server */
function prepareData() {
    const blocks = document.querySelectorAll(".block");
    const data = [];

    blocks.forEach(block => {

        /* ===== BLOCK TEXT ===== */
        const textarea = block.querySelector("textarea");
        if (textarea) {
            const text = textarea.value.trim();
            if (text !== "") {
                data.push({
                    type: "text",
                    value: text
                });
            }
            return; // ⚠️ rất quan trọng
        }

        /* ===== BLOCK IMAGE ===== */
        const img = block.querySelector("img");
        if (img && img.src && img.src.startsWith("data:")) {
            const descInput = block.querySelector(".img-desc");

            data.push({
                type: "image",
                src: img.src,
                desc: descInput ? descInput.value.trim() : ""
            });
        }

    });

    document.getElementById("contentData").value = JSON.stringify(data);
}


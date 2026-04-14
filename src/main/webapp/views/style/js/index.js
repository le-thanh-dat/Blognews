document.addEventListener("DOMContentLoaded", function () {
    const items = document.querySelectorAll(".article-item");
    const loadMoreBtn = document.getElementById("loadMore");

    let currentIndex = 0;
    const step = 5;

    // Ẩn tất cả trước
    items.forEach(item => item.style.display = "none");

    function showNext() {
        for (let i = currentIndex; i < currentIndex + step; i++) {
            if (items[i]) {
                items[i].style.display = "block";
            }
        }
        currentIndex += step;

        if (currentIndex >= items.length) {
            loadMoreBtn.style.display = "none";
        }
    }

    // Hiện 5 bài đầu
    showNext();

    loadMoreBtn.addEventListener("click", showNext);
});

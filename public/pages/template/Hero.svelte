<script>
  import { languages } from '../../static/script/data.js'
</script>

<header id="top" class="hero">
  <div>
    <h1>xtm26 library</h1>
    <p>A personal collection of libraries and modules built from scratch and reused across the projects I maintain.</p>
    <p class="chips">
      {#each languages as item}
        <a href="#{item.id}" style="--tone: {item.tone}">{item.name}</a>
      {/each}
    </p>
  </div>
  <svg viewBox="0 0 200 160" aria-hidden="true">
    <polygon points="10,30 90,85 70,110" fill="#e76f51" />
    <polygon points="70,110 90,85 130,105" fill="#f4a261" />
    <polygon points="90,85 120,10 130,105" fill="#e9c46a" />
    <polygon points="120,10 150,95 130,105" fill="#d8a94a" />
    <polygon points="130,105 175,45 150,115" fill="#2a9d8f" />
    <polygon points="175,45 196,62 172,61" fill="#264653" />
    <polygon points="70,110 130,105 105,145" fill="#c65a3f" />
  </svg>
</header>

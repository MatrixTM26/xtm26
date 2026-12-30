<script>
  import { languages, count } from '../../static/script/data.js'

  const modules = languages.reduce((total, item) => total + count(item), 0)
</script>

<section class="hero">
  <div>
    <h1>Fold once.<br><em>Reuse everywhere.</em></h1>
    <p>xtm26 is a personal collection of libraries and modules, built from scratch and shared across the projects I maintain.</p>
    <p class="actions">
      <a class="button solid" href="#library-java"><i class="fa-solid fa-cubes"></i> Explore modules</a>
      <a class="button" href="#docs"><i class="fa-solid fa-book"></i> Read the docs</a>
    </p>
    <dl>
      <div><dt>Modules</dt><dd>{modules}</dd></div>
      <div><dt>Language folders</dt><dd>{languages.length}</dd></div>
      <div><dt>License</dt><dd>AGPL</dd></div>
    </dl>
  </div>
  <svg class="crane" viewBox="0 0 200 160" aria-hidden="true">
    <polygon class="wing" points="90,85 120,8 132,105" fill="#e9c46a" />
    <polygon points="8,30 90,85 68,112" fill="#e76f51" />
    <polygon points="68,112 90,85 132,105" fill="#f4a261" />
    <polygon points="132,105 176,42 150,117" fill="#2a9d8f" />
    <polygon points="176,42 197,61 171,60" fill="#3a7bd5" />
    <polygon points="68,112 132,105 104,148" fill="#c65a3f" />
    <polygon class="wing" points="90,85 66,22 112,100" fill="#d8a94a" />
  </svg>
</section>

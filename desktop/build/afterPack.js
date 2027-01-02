// Tanda tangan ad-hoc agar aplikasi macOS tanpa sertifikat tetap bisa dijalankan.
exports.default = async (ctx) => {
  if (ctx.electronPlatformName !== 'darwin') return;
  require('child_process').execFileSync('codesign',
    ['--force', '--deep', '--sign', '-', `${ctx.appOutDir}/MySAPANSA.app`], { stdio: 'inherit' });
};

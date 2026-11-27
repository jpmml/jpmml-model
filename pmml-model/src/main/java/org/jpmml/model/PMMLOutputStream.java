/*
 * Copyright (c) 2024 Villu Ruusmann
 */
package org.jpmml.model;

import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

import org.dmg.pmml.Version;

public class PMMLOutputStream extends FilterOutputStream {

	private Version version = null;

	private ByteArrayOutputStream buffer = new ByteArrayOutputStream(1024);


	public PMMLOutputStream(OutputStream os, Version version){
		super(os);

		this.version = Objects.requireNonNull(version);

		if(!version.isStandard()){
			throw new IllegalArgumentException();
		}
	}

	@Override
	public void write(byte[] bytes) throws IOException {
		this.write(bytes, 0, bytes.length);
	}

	@Override
	public void write(byte[] bytes, int offset, int length) throws IOException {

		if(this.buffer != null){

			for(int i = offset, max = offset + length; i < max; i++){
				this.write(bytes[i]);
			}
		} else

		{
			super.out.write(bytes, offset, length);
		}
	}

	@Override
	public void write(int b) throws IOException {

		if(this.buffer != null){
			this.buffer.write(b);

			if(b == '>'){
				String string = this.buffer.toString("UTF-8");

				int begin = string.indexOf('<');
				if(begin < 0){
					throw new IllegalStateException();
				}

				String markup = string.substring(begin);

				if(markup.startsWith("<?")){

					if(markup.endsWith("?>")){
						drain(this.buffer, super.out);
					}
				} else

				if(markup.startsWith("<!--")){

					if(markup.endsWith("-->")){
						drain(this.buffer, super.out);
					}
				} else

				if(markup.startsWith("<!")){

					if(count(markup, '[') == count(markup, ']')){
						drain(this.buffer, super.out);
					}
				} else

				{
					if(!isQuoted(markup)){
						string = string.replace(Version.PMML_4_4.getNamespaceURI(), this.version.getNamespaceURI());

						super.out.write(string.getBytes("UTF-8"));

						this.buffer = null;
					}
				}
			}
		} else

		{
			super.out.write(b);
		}
	}

	@Override
	public void close() throws IOException {

		if(this.buffer != null){
			drain(this.buffer, super.out);

			this.buffer = null;
		}

		super.close();
	}

	static
	private void drain(ByteArrayOutputStream buffer, OutputStream os) throws IOException {
		buffer.writeTo(os);

		buffer.reset();
	}

	static
	private int count(String string, char c){
		int result = 0;

		for(int i = 0; i < string.length(); i++){

			if(string.charAt(i) == c){
				result++;
			}
		}

		return result;
	}

	static
	private boolean isQuoted(String string){
		char quote = 0;

		for(int i = 0; i < string.length(); i++){
			char c = string.charAt(i);

			if(quote == 0){

				if(c == '\"' || c == '\''){
					quote = c;
				}
			} else

			{
				if(c == quote){
					quote = 0;
				}
			}
		}

		return (quote != 0);
	}
}